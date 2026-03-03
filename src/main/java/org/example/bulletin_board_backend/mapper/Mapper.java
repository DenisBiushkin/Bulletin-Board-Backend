package org.example.bulletin_board_backend.mapper;

public interface Mapper<T,K> {

    public K toDto(T data);

    public T toEntity(K data);
}
