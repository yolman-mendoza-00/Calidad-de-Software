package edu.unac.service;

import edu.unac.domain.country.Country;
import edu.unac.domain.exception.ExternalServiceException;
import edu.unac.domain.holiday.Holiday;
import edu.unac.domain.travel.RiskLevel;
import edu.unac.domain.travel.TravelRequest;
import edu.unac.domain.travel.TravelRiskResponse;
import edu.unac.domain.weather.WeatherResponse;
import edu.unac.service.external.CountryClient;
import edu.unac.service.external.HolidayClient;
import edu.unac.service.external.WeatherClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TravelRiskAssessmentService {

    private final WeatherClient weatherClient;
    private final HolidayClient holidayClient;
    private final CountryClient countryClient;

    public TravelRiskAssessmentService(WeatherClient weatherClient,
                                       HolidayClient holidayClient,
                                       CountryClient countryClient) {
        this.weatherClient = weatherClient;
        this.holidayClient = holidayClient;
        this.countryClient = countryClient;
    }

    public TravelRiskResponse assessRisk(TravelRequest request) {


        // Validations

        WeatherResponse weather = weatherClient.getWeather(
                request.getLatitude(),
                request.getLongitude()
        );

        List<Holiday> holidays = holidayClient.getHolidays(
                request.getTravelDate().getYear(),
                request.getCountryCode()
        );

        List<Country> countries = countryClient.getCountry(
                request.getCountryCode()
        );

        if (weather == null || weather.getDaily() == null
                || holidays == null
                || countries == null || countries.isEmpty()) {
            throw new ExternalServiceException("External API error");
        }

        Country country = countries.get(0);

        double temperature = weather.getDaily().getTemperature_2m_max().get(0);
        int rain = weather.getDaily().getPrecipitation_probability_max().get(0);

        long population = country.getPopulation();
        Map<String, String> languages = country.getLanguages();

        boolean ignoreWeather = request.getTravelerExperienceYears() > 10;

        RiskLevel finalRisk = RiskLevel.SAFE;
        String reason = "Optimal conditions for travel";

        // ---------- HIGH RISK ----------

        // Clima (solo si NO se ignora)
        if (!ignoreWeather && temperature < 0) {
            finalRisk = RiskLevel.HIGH_RISK;
            reason = "Extreme sub-zero temperatures detected";
        }

        // Festivos en semana
        if (finalRisk != RiskLevel.HIGH_RISK && holidays.size() >= 3) {
            finalRisk = RiskLevel.HIGH_RISK;
            reason = "High concentration of holidays during the week of travel";
        }

        // Población + experiencia
        if (finalRisk != RiskLevel.HIGH_RISK
                && population > 100_000_000
                && request.getTravelerExperienceYears() < 2) {
            finalRisk = RiskLevel.HIGH_RISK;
            reason = "Destination with high population density and low traveler experience";
        }

        // Presupuesto
        if (finalRisk != RiskLevel.HIGH_RISK) {
            double minCost;
            if (population < 10_000_000) {
                minCost = 1000;
            } else if (population <= 100_000_000) {
                minCost = 2000;
            } else {
                minCost = 3000;
            }

            if (request.getBudget() < minCost) {
                finalRisk = RiskLevel.HIGH_RISK;
                reason = "Insufficient budget for the destination";
            }
        }

        // ----------  MEDIUM RISK ----------

        if (finalRisk == RiskLevel.SAFE) {

            // Lluvia
            if (!ignoreWeather && rain > 80) {
                finalRisk = RiskLevel.MEDIUM_RISK;
                reason = "High probability of rain during the trip";
            }

            // Festivo exacto
            if (finalRisk == RiskLevel.SAFE) {
                LocalDate travelDate = request.getTravelDate();

                boolean isHoliday = holidays.stream()
                        .anyMatch(h -> LocalDate.parse(h.getDate()).equals(travelDate));

                if (isHoliday) {
                    finalRisk = RiskLevel.MEDIUM_RISK;
                    reason = "The trip coincides with a national holiday";
                }
            }

            // Idioma
            if (finalRisk == RiskLevel.SAFE) {
                boolean supportedLanguage = languages.values().stream()
                        .anyMatch(lang ->
                                lang.equalsIgnoreCase("Spanish") ||
                                        lang.equalsIgnoreCase("English")
                        );

                if (!supportedLanguage) {
                    finalRisk = RiskLevel.MEDIUM_RISK;
                    reason = "The language of the destination may present a barrier";
                }
            }
        }

        //
        if (!request.isIncludeReason()) {
            reason = null;
        }

        return new TravelRiskResponse(finalRisk, reason);
    }
}