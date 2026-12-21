package id.ac.umy.umyfind.ui.claims

import id.ac.umy.umyfind.data.model.Claim
import id.ac.umy.umyfind.data.model.ClaimStatus
import id.ac.umy.umyfind.data.model.Page
import id.ac.umy.umyfind.data.repository.ClaimRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import id.ac.umy.umyfind.ui.common.PagedListViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * A searchable claim list with a status filter (CLM-7). Students see their own claims,
 * admins see every claim and start on PENDING so they can review them.
 */
class ClaimListViewModel(
    private val claims: ClaimRepository,
    private val forAdmin: Boolean,
) : PagedListViewModel<Claim>({ it.id }) {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _status = MutableStateFlow(if (forAdmin) ClaimStatus.PENDING else null)
    val status: StateFlow<ClaimStatus?> = _status.asStateFlow()

    init {
        reload()
        refreshOnChanges(claims.changes)
    }

    fun onQueryChange(value: String) {
        _query.value = value
        reloadAfterTyping()
    }

    fun selectStatus(status: ClaimStatus?) {
        _status.value = status
        reload()
    }

    override suspend fun fetchPage(page: Int): Result<Page<Claim>> =
        if (forAdmin) claims.getAllClaims(_query.value, _status.value, page)
        else claims.getMyClaims(_query.value, _status.value, page)

    companion object {
        val StudentFactory = appViewModelFactory { ClaimListViewModel(it.claimRepository, forAdmin = false) }
        val AdminFactory = appViewModelFactory { ClaimListViewModel(it.claimRepository, forAdmin = true) }
    }
}
