package org.example.bulletin_board_backend.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.bulletin_board_backend.dto.request.CommentCreateDto;
import org.example.bulletin_board_backend.dto.response.CommentResponse;
import org.example.bulletin_board_backend.entity.AdvertisementEntity;
import org.example.bulletin_board_backend.entity.CommentEntity;
import org.example.bulletin_board_backend.entity.UserEntity;
import org.example.bulletin_board_backend.mapper.CommentMapper;
import org.example.bulletin_board_backend.repository.AdvertisementRepository;
import org.example.bulletin_board_backend.repository.CommentRepository;
import org.example.bulletin_board_backend.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final AdvertisementRepository advertisementRepository;
    private final CommentMapper commentMapper;

    @Transactional
    public CommentResponse createComment(CommentCreateDto dto, String keycloakId) {
        // Проверка пользователя по UUID из Keycloak
        //TODO уже есть в UserService
        List<UserEntity> userEntities = userRepository.findByKeycloakId(keycloakId);
        if (userEntities.isEmpty()){
            throw new UsernameNotFoundException("User by JWT not found");
        }
        var user = userEntities.stream().findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("User by JWT not found"));

        // Проверка объявления
        AdvertisementEntity ad = advertisementRepository.findById(dto.getAdvertisementId())
                .orElseThrow(() -> new EntityNotFoundException("Объявление не найдено"));

        CommentEntity comment = new CommentEntity();
        comment.setUser(user);
        comment.setAdvertisement(ad);
        comment.setContent(dto.getContent());

        CommentEntity savedComment = commentRepository.save(comment);

        return commentMapper.toResponse(savedComment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByAdvertisement(Long adId) {
        return commentRepository.findAllByAdvertisementIdOrderByCreatedAtDesc(adId)
                .stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteComment(Long commentId, String keycloakId) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Комментарий не найден"));

        // Проверка прав
        //TODO if (!isAdmin && !isAuthor)
        if (!comment.getUser().getKeycloakId().equals(keycloakId)) {
            throw new AccessDeniedException("Вы не можете удалить чужой комментарий");
        }

        commentRepository.delete(comment);
    }
}