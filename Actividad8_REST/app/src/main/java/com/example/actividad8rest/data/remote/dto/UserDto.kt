package com.example.actividad8rest.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Recurso /users. Ejemplo claro de objetos anidados:
 * user -> address -> geo y user -> company.
 */
@Serializable
data class UserDto(
    val id: Int = 0,
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val website: String = "",
    val address: AddressDto = AddressDto(),
    val company: CompanyDto = CompanyDto()
)

@Serializable
data class AddressDto(
    val street: String = "",
    val suite: String = "",
    val city: String = "",
    val zipcode: String = "",
    val geo: GeoDto = GeoDto()
)

@Serializable
data class GeoDto(
    val lat: String = "",
    val lng: String = ""
)

@Serializable
data class CompanyDto(
    val name: String = "",
    val catchPhrase: String = "",
    val bs: String = ""
)
