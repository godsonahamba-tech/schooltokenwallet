package org.stw.services.inprogress;

import org.stw.infra.caching.DynamoDbCache;
import org.stw.interfaces.caching.DbCache;
import org.stw.interfaces.inprogress.InProgressService;
import org.stw.models.Constants;
import org.stw.models.InProgress;

import java.util.List;

public class InProgressServiceImpl implements InProgressService {

    private DbCache dto;
    private String inProgressT;

    public InProgressServiceImpl(){
        dto = new DynamoDbCache();
        inProgressT = Constants.DynamoTables.InProgress;
    }
    @Override
    public InProgress getInProgress(String walletId) {
        return dto.getObject(walletId, inProgressT, InProgress.class);
    }

    @Override
    public void deleteInProgress(String walletId) {
        dto.deleteCacheEntry(InProgress.class, inProgressT, walletId);
    }

    @Override
    public List<InProgress> getAllInProgress() {
        return dto.getAllObjects(inProgressT, InProgress.class);
    }
}
