package com.agrotrace.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrotrace.app.data.models.CreateEventRequest
import com.agrotrace.app.data.models.CreateLotRequest
import com.agrotrace.app.data.models.EventModel
import com.agrotrace.app.data.models.LotModel
import com.agrotrace.app.data.repository.LotRepository
import com.agrotrace.app.utils.Resource
import kotlinx.coroutines.launch

/**
 * ViewModel de lotes y trazabilidad.
 * Usado tanto por el productor como por el consumidor.
 */
class LotViewModel(private val repository: LotRepository) : ViewModel() {

    private val _lots = MutableLiveData<Resource<List<LotModel>>>()
    val lots: LiveData<Resource<List<LotModel>>> = _lots

    private val _lotDetail = MutableLiveData<Resource<LotModel>>()
    val lotDetail: LiveData<Resource<LotModel>> = _lotDetail

    private val _createLotState = MutableLiveData<Resource<LotModel>>()
    val createLotState: LiveData<Resource<LotModel>> = _createLotState

    private val _addEventState = MutableLiveData<Resource<EventModel>>()
    val addEventState: LiveData<Resource<EventModel>> = _addEventState

    private val _traceState = MutableLiveData<Resource<LotModel>>()
    val traceState: LiveData<Resource<LotModel>> = _traceState

    fun loadMyLots() {
        _lots.value = Resource.Loading
        viewModelScope.launch {
            _lots.value = repository.getMyLots()
        }
    }

    fun loadLotDetail(lotId: String) {
        _lotDetail.value = Resource.Loading
        viewModelScope.launch {
            _lotDetail.value = repository.getLotDetail(lotId)
        }
    }

    fun createLot(request: CreateLotRequest) {
        _createLotState.value = Resource.Loading
        viewModelScope.launch {
            _createLotState.value = repository.createLot(request)
        }
    }

    fun addEvent(lotId: String, eventType: String, description: String?, location: String?) {
        _addEventState.value = Resource.Loading
        viewModelScope.launch {
            val request = CreateEventRequest(
                eventType = eventType,
                description = description?.takeIf { it.isNotBlank() },
                location = location?.takeIf { it.isNotBlank() }
            )
            _addEventState.value = repository.addEvent(lotId, request)
        }
    }

    fun loadTrace(lotId: String) {
        _traceState.value = Resource.Loading
        viewModelScope.launch {
            _traceState.value = repository.getTrace(lotId)
        }
    }
}
