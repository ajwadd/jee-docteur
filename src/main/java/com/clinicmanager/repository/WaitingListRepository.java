package com.clinicmanager.repository;

import com.clinicmanager.model.WaitingList;

import java.util.List;

public class WaitingListRepository extends GenericRepository<WaitingList> {

    public List<WaitingList> findAllUnprocessed() {
        return findByQuery(
            "SELECT w FROM WaitingList w WHERE w.processed = false ORDER BY w.createdAt ASC"
        );
    }
}
