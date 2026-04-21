package org.example.bulletin_board_backend.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.response.advertisement.ListingAdvertisementDto;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.entity.UserFavoriteEntity;
import org.example.bulletin_board_backend.mapper.AdvertisementMapper;
import org.example.bulletin_board_backend.repository.AdvertisementRepository;
import org.example.bulletin_board_backend.repository.UserFavoriteRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sound.midi.MidiSystem;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final UserFavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementMapper advertisementMapper;

    private final AdvertisementService advertisementService;

    @Transactional
    public void addToFavorites(Long adId, String keycloakId) {
        UserEntity user = findUser(keycloakId);
        
        // Проверка на существование, чтобы не ловить исключение Unique Constraint
        if (favoriteRepository.existsByUserIdAndAdvertisementId(user.getId(), adId)) {
            return;
        }

        AdvertisementEntity ad = advertisementRepository.findById(adId)
                .orElseThrow(() -> new EntityNotFoundException("Объявление не найдено"));

        UserFavoriteEntity favorite = new UserFavoriteEntity();
        favorite.setUser(user);
        favorite.setAdvertisement(ad);
        favoriteRepository.save(favorite);
    }

    @Transactional(readOnly = true)
    public List<ListingAdvertisementDto> getMyFavorites(String keycloakId) {
        //
        UserEntity user = findUser(keycloakId);
        //
        List<Long> favoriteAdIds = favoriteRepository.findAllByUserId(user.getId())
                .stream()
                .map(favorite -> favorite.getAdvertisement().getId())
                .collect(Collectors.toList());
        //
        if (favoriteAdIds.isEmpty()) {
            return Collections.emptyList();
        }

        return advertisementService.getListAdvertisementsByIds(favoriteAdIds);
    }

    @Transactional
    public void removeFromFavorites(Long adId, String keycloakId) {
        UserEntity user = findUser(keycloakId);
        favoriteRepository.deleteByUserIdAndAdvertisementId(user.getId(), adId);
    }

    //TODO дубликат
    private UserEntity findUser(String keycloakId) {
        //TODO капитальное нарушение DRY
        List<UserEntity> userEntities = userRepository.findByKeycloakId(keycloakId);
        if (userEntities.isEmpty()){
            throw new UsernameNotFoundException("User by JWT not found");
        }
        var user = userEntities.stream().findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("User by JWT not found"));
        return user;
    }
}