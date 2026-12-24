package com.deal.service;

import com.deal.dto.ClientDto;
import com.deal.dto.PassportDto;
import com.deal.entity.Client;
import com.deal.mappers.ClientMapper;
import com.deal.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientMapper clientMapper;
    public final ClientRepository clientRepository;

    @Transactional
    public Client createNewClient(ClientDto clientDto, PassportDto passport) {
        Client client = this.clientMapper.toEntity(clientDto);
        client.setPassport(passport);

        this.clientRepository.save(client);

        return client;
    }
}
