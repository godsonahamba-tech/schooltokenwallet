package org.stw.infra.caching;

import org.stw.interfaces.caching.DbCache;
import org.stw.models.Constants.DynamoTables;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

import java.net.URI;
import java.util.List;
import java.util.Map;

public class DynamoDbCache implements DbCache {

    private static final Map<String, String> TABLE_VARIABLES = Map.of(
            DynamoTables.Users, "DYNAMODB_USERS_TABLE",
            DynamoTables.Authentications, "DYNAMODB_AUTHENTICATIONS_TABLE",
            DynamoTables.Transactions, "DYNAMODB_TRANSACTIONS_TABLE",
            DynamoTables.TransactionDetails, "DYNAMODB_TRANSACTION_DETAILS_TABLE",
            DynamoTables.InProgress, "DYNAMODB_IN_PROGRESS_TABLE"
    );

    private final boolean local;
    private final DynamoDbEnhancedClient enhancedClient;

    public DynamoDbCache() {
        String endpoint = System.getenv("DYNAMODB_ENDPOINT");
        local = "true".equalsIgnoreCase(System.getenv("AWS_SAM_LOCAL"))
                || (endpoint != null && !endpoint.isBlank());
        DynamoDbClientBuilder builder = DynamoDbClient.builder();
        if (local) {
            if (endpoint == null || endpoint.isBlank()) {
                endpoint = "http://dynamodb:8000";
            }
            builder.endpointOverride(URI.create(endpoint))
                    .region(Region.US_EAST_1)
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")));
        }
        enhancedClient = DynamoDbEnhancedClient.builder().dynamoDbClient(builder.build()).build();
    }

    private <T> DynamoDbTable<T> setTable(Class<T> cacheEntryClass, String tableName) {
        if (local) {
            DynamoDbTable<T> table = enhancedClient.table(tableName, TableSchema.fromBean(cacheEntryClass));
            createTableIfNotExists(table);
            return table;
        }

        String variable = TABLE_VARIABLES.get(tableName);
        String deployedName = variable == null ? null : System.getenv(variable);
        if (deployedName == null || deployedName.isBlank()) {
            throw new IllegalStateException("Missing DynamoDB table configuration for " + tableName);
        }
        return enhancedClient.table(deployedName, TableSchema.fromBean(cacheEntryClass));
    }

    private void createTableIfNotExists(DynamoDbTable<?> table) {
        try {
            table.describeTable();
        } catch (ResourceNotFoundException e) {
            table.createTable();
        }
    }

    @Override
    public <T> void storeObject(Class<T> cacheEntryClass, String tableName, T cacheValue) {
        try {
            setTable(cacheEntryClass, tableName).putItem(cacheValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public <T> void storeObjectWithUniquePk(Class<T> cacheEntryClass, String tableName, T cacheValue, String attributeName) {
        Expression conditionExpression = Expression.builder()
                .expression("attribute_not_exists(#attr)")
                .expressionNames(Map.of("#attr", attributeName))
                .build();

        PutItemEnhancedRequest<T> putRequest = PutItemEnhancedRequest.builder(cacheEntryClass)
                .item(cacheValue)
                .conditionExpression(conditionExpression)
                .build();

        try {
            setTable(cacheEntryClass, tableName).putItem(putRequest);
        } catch (ConditionalCheckFailedException e) {
            // Handle duplicate user (e.g., return HTTP 409 Conflict)
            throw new RuntimeException("Entry with this ID already exists", e);
        }

    }

    public <T> void storeObjectWithUniquePkAndSk(Class<T> cacheEntryClass, String tableName, T cacheValue, String pK, String sK) {
        Expression conditionExpression = Expression.builder()
                .expression("attribute_not_exists(#pK) AND attribute_not_exists(#sK)")
                .expressionNames(Map.of(
                        "#pK", pK,
                        "#sK", sK
                ))
                .build();
        PutItemEnhancedRequest<T> putRequest = PutItemEnhancedRequest.builder(cacheEntryClass)
                .item(cacheValue)
                .conditionExpression(conditionExpression)
                .build();

        try {
            setTable(cacheEntryClass, tableName).putItem(putRequest);
        } catch (ConditionalCheckFailedException e) {
            // Handle duplicate user (e.g., return HTTP 409 Conflict)
            throw new RuntimeException("Entry with this ID already exists", e);
        }
    }

    @Override
    public <T> T getObject(String cacheKey, String tableName, Class<T> cacheEntryClass) {
        Key key = Key.builder().partitionValue(cacheKey).build();
        return setTable(cacheEntryClass, tableName).getItem(key);
    }

    @Override
    public <T> List<T> getAllObjects(String tableName, Class<T> cacheEntryClass) {
        return setTable(cacheEntryClass, tableName)
                .scan()
                .items()
                .stream()
                .toList();
    }

    @Override
    public <T> List<T> getObjectsByPk(String tableName, Class<T> cacheEntryClass, String Pk) {
        QueryConditional queryConditional = QueryConditional.keyEqualTo(
                Key.builder()
                    .partitionValue(Pk)
                    .build()
        );
        return setTable(cacheEntryClass, tableName)
                .query(queryConditional)
                .items()
                .stream().toList();
    }

    @Override
    public <T> List<T> getObjectsByPkAndSk(String tableName, Class<T> cacheEntryClass, String Pk, String Sk) {
        Key key = Key.builder()
                .partitionValue(Pk)
                .sortValue(Sk)
                .build();

        QueryConditional queryConditional = QueryConditional.keyEqualTo(key);

        return setTable(cacheEntryClass, tableName)
                .query(queryConditional)
                .items()
                .stream()
                .toList();
    }

    @Override
    public <T> void updateObject(Class<T> cacheEntryClass, String tableName, T cacheValue) {
        try {
            setTable(cacheEntryClass, tableName).updateItem(cacheValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public <T> void deleteCacheEntry(Class<T> cacheEntryClass, String tableName, String cacheKey) {
        Key key = Key.builder().partitionValue(cacheKey).build();
        setTable(cacheEntryClass, tableName).deleteItem(key);
    }
}
