package org.example.bulletin_board_backend.service;


import lombok.extern.slf4j.Slf4j;
import org.example.bulletin_board_backend.repository.StorageRepository;
import org.mapstruct.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class StorageService {

    private final StorageRepository storageRepository;

    public StorageService (StorageRepository storageRepository) {
        this.storageRepository = storageRepository;
    }

    void test(){

    }

}
