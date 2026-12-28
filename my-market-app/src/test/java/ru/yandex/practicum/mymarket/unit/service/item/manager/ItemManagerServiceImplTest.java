package ru.yandex.practicum.mymarket.unit.service.item.manager;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.dto.item.CreateItemDto;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageService;
import ru.yandex.practicum.mymarket.service.item.manager.ItemManagerServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest
public class ItemManagerServiceImplTest {

    @MockitoBean
    private ItemImageStorageService imageStorageService;

    @MockitoBean
    private ItemRepository itemRepository;

    @Autowired
    private ItemManagerServiceImpl service;


    private CreateItemDto dto() {
        return new CreateItemDto("title1", "desc1", 342L);
    }

    private MultipartFile imageFile() {
        return new MockMultipartFile("image", "image.png", "image/png", "data".getBytes());
    }

    private MultipartFile emptyImageFile() {
        return new MockMultipartFile("image", "image.png", "image/png", new byte[0]);
    }

    private Item capturedSavedItem() {
        ArgumentCaptor<Item> captor = ArgumentCaptor.forClass(Item.class);
        verify(itemRepository).save(captor.capture());
        return captor.getValue();
    }


    @Nested
    class Create {

        @Test
        void withImage_savesFileAndPassesFilenameToItem() {
            MultipartFile image = imageFile();
            when(imageStorageService.save(image)).thenReturn("generated-uuid.png");

            service.create(dto(), image);

            verify(imageStorageService).save(image);
            Item saved = capturedSavedItem();
            assertThat(saved.getImgPath()).isEqualTo("generated-uuid.png");
        }

        @Test
        void withImage_savesItemFields() {
            MultipartFile image = imageFile();
            when(imageStorageService.save(image)).thenReturn("generated-uuid.png");

            service.create(dto(), image);

            Item saved = capturedSavedItem();
            assertThat(saved.getId()).isNull();
            assertThat(saved.getTitle()).isEqualTo("title1");
            assertThat(saved.getDescription()).isEqualTo("desc1");
            assertThat(saved.getPrice()).isEqualTo(342L);
        }

        @Test
        void nullImage_doesNotSaveFile() {
            service.create(dto(), null);

            verifyNoInteractions(imageStorageService);
            Item saved = capturedSavedItem();
            assertThat(saved.getImgPath()).isNull();
        }

        @Test
        void emptyImage_doesNotSaveFile() {
            MultipartFile image = emptyImageFile();

            service.create(dto(), image);

            verifyNoInteractions(imageStorageService);
            Item saved = capturedSavedItem();
            assertThat(saved.getImgPath()).isNull();
        }

        @Test
        void nullImage_stillSavesItem() {
            service.create(dto(), null);

            verify(itemRepository).save(any(Item.class));
            Item saved = capturedSavedItem();
            assertThat(saved.getTitle()).isEqualTo("title1");
            assertThat(saved.getDescription()).isEqualTo("desc1");
            assertThat(saved.getPrice()).isEqualTo(342L);
        }

        @Test
        void emptyImage_stillSavesItem() {
            service.create(dto(), emptyImageFile());

            verify(itemRepository).save(any(Item.class));
            Item saved = capturedSavedItem();
            assertThat(saved.getTitle()).isEqualTo("title1");
            assertThat(saved.getImgPath()).isNull();
        }
    }
}