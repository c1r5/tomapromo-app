package br.com.tomapromo.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.sources.DataException
import br.com.tomapromo.app.data.sources.OffersApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeScreenViewModel(private val offersRepository: OffersRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var nextPageJob: Job? = null
    private var currentPage = 0
    private var hasNextPage = true

    init {
        loadOffers()
    }

    fun loadOffers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            currentPage = 0
            hasNextPage = true
            nextPageJob?.cancel()
            _uiState.value = HomeUiState.Loading

            offersRepository.getOffers(page = OffersApi.FIRST_PAGE)
                .onSuccess { page ->
                    currentPage = page.page
                    hasNextPage = page.hasNextPage
                    _uiState.value = HomeUiState.Content(page.offers.toProductModels())
                }
                .onFailure { throwable ->
                    _uiState.value = HomeUiState.Error(throwable.toUserMessage())
                }
        }
    }

    fun loadNextPage() {
        val content = _uiState.value as? HomeUiState.Content ?: return
        if (!hasNextPage || nextPageJob?.isActive == true) return

        nextPageJob = viewModelScope.launch {
            val nextPage = currentPage + 1
            offersRepository.getOffers(page = nextPage)
                .onSuccess { page ->
                    currentPage = page.page
                    hasNextPage = page.hasNextPage
                    _uiState.value = HomeUiState.Content(
                        products = content.products + page.offers.toProductModels()
                    )
                }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is DataException.Network -> "Sem conexão. Verifique sua internet e tente novamente."
        is DataException.Http -> "Não foi possível carregar as promoções (erro $code)."
        else -> "Algo deu errado ao carregar as promoções."
    }
}
