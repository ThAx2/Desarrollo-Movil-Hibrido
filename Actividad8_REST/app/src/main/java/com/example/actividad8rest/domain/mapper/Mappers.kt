package com.example.actividad8rest.domain.mapper

import com.example.actividad8rest.data.remote.dto.CommentDto
import com.example.actividad8rest.data.remote.dto.CompanyDto
import com.example.actividad8rest.data.remote.dto.GeoDto
import com.example.actividad8rest.data.remote.dto.AddressDto
import com.example.actividad8rest.data.remote.dto.PostDto
import com.example.actividad8rest.data.remote.dto.UserDto
import com.example.actividad8rest.domain.model.Comentario
import com.example.actividad8rest.domain.model.Direccion
import com.example.actividad8rest.domain.model.Empresa
import com.example.actividad8rest.domain.model.Publicacion
import com.example.actividad8rest.domain.model.Usuario

// DTO (JSON) -> Modelo de dominio

fun PostDto.aDominio(): Publicacion = Publicacion(
    id = id,
    usuarioId = userId,
    titulo = title,
    cuerpo = body
)

fun UserDto.aDominio(): Usuario = Usuario(
    id = id,
    nombre = name,
    usuario = username,
    correo = email,
    telefono = phone,
    sitioWeb = website,
    direccion = address.aDominio(),
    empresa = company.aDominio()
)

fun AddressDto.aDominio(): Direccion = Direccion(
    calle = street,
    suite = suite,
    ciudad = city,
    codigoPostal = zipcode,
    latitud = geo.lat,
    longitud = geo.lng
)

fun GeoDto.aDominio(): Pair<String, String> = lat to lng

fun CompanyDto.aDominio(): Empresa = Empresa(
    nombre = name,
    eslogan = catchPhrase,
    actividades = bs
)

fun CommentDto.aDominio(): Comentario = Comentario(
    id = id,
    publicacionId = postId,
    nombre = name,
    correo = email,
    cuerpo = body
)

// Modelo de dominio -> DTO (para POST, PUT y para mostrar el JSON original)

fun Publicacion.aDto(): PostDto = PostDto(
    id = id,
    userId = usuarioId,
    title = titulo,
    body = cuerpo
)

fun Usuario.aDto(): UserDto = UserDto(
    id = id,
    name = nombre,
    username = usuario,
    email = correo,
    phone = telefono,
    website = sitioWeb,
    address = AddressDto(
        street = direccion.calle,
        suite = direccion.suite,
        city = direccion.ciudad,
        zipcode = direccion.codigoPostal,
        geo = GeoDto(lat = direccion.latitud, lng = direccion.longitud)
    ),
    company = CompanyDto(
        name = empresa.nombre,
        catchPhrase = empresa.eslogan,
        bs = empresa.actividades
    )
)
