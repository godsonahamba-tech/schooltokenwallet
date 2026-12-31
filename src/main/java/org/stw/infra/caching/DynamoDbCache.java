package org.stw.infra.caching;

import org.stw.interfaces.caching.DbCache;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

import java.net.URI;
import java.util.List;
import java.util.Map;

public class DynamoDbCache implements DbCache {

    private DynamoDbClient ddb = DynamoDbClient.builder()
            .endpointOverride(URI.create(System.getenv("DYNAMODB_ENDPOINT")))
            .region(Region.US_EAST_1)
            .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")))
            .build();

    private DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
            .dynamoDbClient(ddb)
            .build();

    private <T> DynamoDbTable<T> setTable(Class<T> cacheEntryClass, String tableName) {
        DynamoDbTable<T> dynamoTable = enhancedClient.table(
                tableName,
                TableSchema.fromBean(cacheEntryClass)
        );
        createTableIfNotExists(dynamoTable);
        return dynamoTable;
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
