# Práctica: Consumo de API REST (Retrofit + Gson + Coroutines/Flow)

API: [Rick and Morty API](https://rickandmortyapi.com/documentation) (pública, sin clave).
Endpoint: `GET https://rickandmortyapi.com/api/character?page=1&name=rick`

## Funciones
- Lista de personajes con imagen, estado, especie, origen, ubicación y número de episodios.
- Búsqueda por nombre con *debounce* (Flow) de 400 ms.
- Paginación automática al acercarse al final de la lista.
- Estados de carga, error con botón Reintentar y "sin resultados" (la API responde 404).
- Peticiones asíncronas con funciones `suspend` de Retrofit y `viewModelScope`.

## Estructura
- `data/Models.kt`: data classes que reflejan el JSON.
- `data/RickAndMortyApi.kt`: interfaz Retrofit (`@GET`).
- `data/ApiClient.kt`: Retrofit + OkHttp + convertidor Gson.
- `data/CharacterRepository.kt`: llamada a la API y manejo del 404.
- `ui/CharactersViewModel.kt`: estado (`StateFlow`) y lógica.
- `ui/CharactersScreen.kt`: interfaz con Jetpack Compose.

## Ejecución
Abrir en Android Studio, esperar Gradle Sync (SDK 35, requiere internet) y ejecutar (API 24 o superior).

## Pruebas sugeridas
1. Abrir con internet: debe verse el indicador de carga y luego la lista.
2. Bajar la lista: deben cargarse más páginas.
3. Buscar "rick" y luego "zzzz" (sin resultados).
4. Activar modo avión y abrir la app (o buscar): debe verse el error y el botón Reintentar.

## Subir a GitHub (repositorio público)
    git init
    git add .
    git commit -m "Consumo de API REST con Retrofit, Gson y Coroutines"
    git branch -M main
    git remote add origin https://github.com/USUARIO/REPOSITORIO.git
    git push -u origin main
