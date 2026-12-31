package org.stw.interfaces.inprogress;

import org.stw.models.InProgress;

import java.util.List;

public interface InProgressService {
    InProgress getInProgress(String walletId);
    void deleteInProgress(String walletId);
    List<InProgress> getAllInProgress();

}
