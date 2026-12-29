package com.example

import com.example.data.model.AtmosphericTelemetry
import com.example.data.model.CityLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testCityLocationModel() {
    val city = CityLocation(
      name = "Berlin",
      latitude = 52.52,
      longitude = 13.405,
      country = "Germany",
      countryCode = "DE"
    )
    assertEquals("Berlin", city.name)
    assertEquals(52.52, city.latitude, 0.001)
  }

  @Test
  fun testFutureProjectionsRepository() {
    val city = CityLocation(
      name = "Frankfurt",
      latitude = 50.1109,
      longitude = 8.6821,
      country = "Germany",
      countryCode = "DE"
    )
    val projections5 = com.example.data.repository.FutureScenarioRepository.generateProjections(
      city = city,
      horizonYears = 5,
      scope = com.example.data.model.PredictionScope.CITY
    )
    assertTrue(projections5.isNotEmpty())
    assertEquals(5, projections5.first().horizonYears)
    assertEquals(2031, projections5.first().targetYear)

    val projections100 = com.example.data.repository.FutureScenarioRepository.generateProjections(
      city = city,
      horizonYears = 100,
      scope = com.example.data.model.PredictionScope.GLOBAL
    )
    assertTrue(projections100.isNotEmpty())
    assertEquals(100, projections100.first().horizonYears)
    assertEquals(2126, projections100.first().targetYear)
  }
}
