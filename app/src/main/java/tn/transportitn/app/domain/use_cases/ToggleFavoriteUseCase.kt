package tn.transportitn.app.domain.use_cases

import tn.transportitn.app.data.repositories.FavoritesRepository
import tn.transportitn.app.domain.models.Station
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    suspend operator fun invoke(station: Station) = repository.toggleFavorite(station.uniqueKey)
}