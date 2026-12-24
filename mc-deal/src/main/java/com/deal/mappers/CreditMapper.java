package com.deal.mappers;

import com.deal.dto.CreditDto;
import com.deal.dto.ScoringDataDto;
import com.deal.entity.Client;
import com.deal.entity.Credit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CreditMapper {

    CreditDto toDto(Credit entity);

    Credit toEntity(CreditDto dto);
}
