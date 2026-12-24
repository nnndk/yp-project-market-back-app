package ru.yandex.practicum.mymarket.service.storage.name;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UUIDUniqueFileNameServiceImpl implements UniqueFileNameService {

    @Override
    public String generateFileName() {
        return UUID.randomUUID().toString();
    }
}
