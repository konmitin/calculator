package com.deal.mappers;

import com.deal.dto.ClientDto;
import com.deal.dto.LoanStatementRequestDto;
import com.deal.entity.Client;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientDto fromStatementRequest(LoanStatementRequestDto statementRequestDto);

    ClientDto toDto(Client entity);

    Client toEntity(ClientDto dto);
}
