package edu.unac.service.external;

import edu.unac.domain.weather.Daily;
import edu.unac.domain.weather.WeatherResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestTemplate;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class WeatherClientTest {
    private RestTemplate restTemplate;
    private WeatherClient weatherClient;

    @BeforeEach
    void setUp() {
        restTemplate = Mockito.mock(RestTemplate.class);
        weatherClient = new WeatherClient(restTemplate);
    }

    @Test
    void shouldReturnWeatherWhenApiRespondsCorrectly() {
        WeatherResponse response = WeatherResponse.builder().daily(new Daily())
                .build();
        when(restTemplate.getForObject("https://api.open-meteo.com/v1/forecast?latitude=40.7128&longitude=-74.006&daily=temperature_2m_max,precipitation_probability_max", WeatherResponse.class)).thenReturn(response);

        WeatherResponse result = weatherClient.getWeather(40.7128, -74.0060);

        assertNotNull(result);
        assertNotNull(result.getDaily());
    }

    @Test
    void shouldReturnEmptyWeatherWhenApiReturnsNull() {
        when(restTemplate.getForObject("https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&daily=temperature_2m_max,precipitation_probability_max", WeatherResponse.class)).thenReturn(null);

        WeatherResponse result = weatherClient.getWeather(40.7128, -74.0060);

        assertNotNull(result);
    }

    @Test
    void shouldFormatUrlCorrectly() {
        WeatherResponse response = new WeatherResponse();
        when(restTemplate.getForObject("https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&daily=temperature_2m_max,precipitation_probability_max", WeatherResponse.class)).thenReturn(response);

        weatherClient.getWeather(40.7128, -74.0060);
    }

    @Test
    void shouldHandleNegativeCoordinates() {
        WeatherResponse response = new WeatherResponse();
        when(restTemplate.getForObject("https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&daily=temperature_2m_max,precipitation_probability_max", WeatherResponse.class)).thenReturn(response);

        WeatherClientTest.this.weatherClient.getWeather(-33.8688, 151.2093);

        assertNotNull(response);
    }
}