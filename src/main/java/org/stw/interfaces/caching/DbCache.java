package org.stw.interfaces.caching;

import java.util.List;

public interface DbCache {
    <T> void storeObject(Class<T> cacheEntryClass, String tableName, T cacheValue);
    <T> void storeObjectWithUniquePk(Class<T> cacheEntryClass, String tableName, T cacheValue, String attributeName);
    <T> void storeObjectWithUniquePkAndSk(Class<T> cacheEntryClass, String tableName, T cacheValue, String pK, String sK);
    <T> T getObject(String cacheKey, String tableName, Class<T> cacheEntryClass);
    <T> List<T> getAllObjects(String tableName, Class<T> cacheEntryClass);
    <T> List<T> getObjectsByPk(String tableName, Class<T> cacheEntryClass, String Pk);
    <T> List<T> getObjectsByPkAndSk(String tableName, Class<T> cacheEntryClass, String Pk, String Sk);
    <T> void updateObject(Class<T> cacheEntryClass, String tableName, T cacheValue);
    <T> void deleteCacheEntry(Class<T> cacheEntryClass, String tableName, String cacheKey);
}
