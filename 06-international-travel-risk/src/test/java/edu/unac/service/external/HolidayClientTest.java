package edu.unac.service.external;

import edu.unac.domain.holiday.Holiday;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HolidayClientTest {

    private RestTemplate restTemplate;
    private HolidayClient holidayClient;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        holidayClient = new HolidayClient(restTemplate);
    }

    @Test
    void shouldReturnHolidayList_whenApiReturnsData() {

        int year = 2024;
        String country = "CO";

        Holiday holiday1 = new Holiday();
        Holiday holiday2 = new Holiday();

        Holiday[] mockResponse = {holiday1, holiday2};

        when(restTemplate.getForObject(
                anyString(),
                eq(Holiday[].class))
        ).thenReturn(mockResponse);


        List<Holiday> result = holidayClient.getHolidays(year, country);


        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(holiday1, result.get(0));
        assertEquals(holiday2, result.get(1));

        verify(restTemplate, times(1))
                .getForObject(contains("2024"), eq(Holiday[].class));
    }

    @Test
    void shouldReturnEmptyList_whenApiReturnsNull() {
        // Arrange
        when(restTemplate.getForObject(
                anyString(),
                eq(Holiday[].class))
        ).thenReturn(null);

        // Act
        List<Holiday> result = holidayClient.getHolidays(2024, "CO");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}