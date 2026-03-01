package com.zky.database.mappers.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.zky.database.domain.dto.BookDto;
import com.zky.database.domain.entities.BookEntity;
import com.zky.database.mappers.Mapper;

@Component
public class BookMapperImpl implements Mapper<BookEntity, BookDto> {
     private ModelMapper modelMapper;

    public BookMapperImpl(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    @Override
    public BookDto mapTo(BookEntity bookEntity) {
        return modelMapper.map(bookEntity, BookDto.class);
    }

    @Override
    public BookEntity mapFrom(BookDto bookDto) {
        return modelMapper.map(bookDto, BookEntity.class);
    }
}
