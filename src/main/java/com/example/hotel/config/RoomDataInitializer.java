package com.example.hotel.config;

import com.example.hotel.model.DeluxeRoom;
import com.example.hotel.model.Room;
import com.example.hotel.model.StandardRoom;
import com.example.hotel.model.SuiteRoom;
import com.example.hotel.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class RoomDataInitializer {

    @Bean
    CommandLineRunner addSampleRooms(RoomRepository roomRepository) {
        return args -> {
            if (roomRepository.count() == 0) {
                List<Room> sampleRooms = List.of(
                        new StandardRoom("101", new BigDecimal("120.00")),
                        new StandardRoom("102", new BigDecimal("120.00")),
                        new StandardRoom("103", new BigDecimal("135.00")),
                        new StandardRoom("201", new BigDecimal("185.00")),
                        new StandardRoom("202", new BigDecimal("185.00")),
                        new DeluxeRoom("301", new BigDecimal("240.00")),
                        new DeluxeRoom("302", new BigDecimal("255.00")),
                        new DeluxeRoom("303", new BigDecimal("255.00")),
                        new SuiteRoom("401", new BigDecimal("390.00")),
                        new SuiteRoom("402", new BigDecimal("425.00"))
                );
                roomRepository.saveAll(sampleRooms);
            }
        };
    }
}
