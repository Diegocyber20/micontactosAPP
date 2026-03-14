package com.example.micontactosapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.micontactosapp.model.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

enum class SortOrder {
    NAME, DATE
}

class ContactViewModel : ViewModel() {
    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NAME)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    val filteredContacts = combine(_contacts, _searchQuery, _sortOrder) { contacts, query, order ->
        val filtered = if (query.isEmpty()) {
            contacts
        } else {
            contacts.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.phone.contains(query) ||
                        it.email.contains(query, ignoreCase = true)
            }
        }
        
        when (order) {
            SortOrder.NAME -> filtered.sortedBy { it.name }
            SortOrder.DATE -> filtered.sortedByDescending { it.createdAt }
        }
    }

    fun addContact(contact: Contact) {
        _contacts.value += contact
    }

    fun updateContact(updatedContact: Contact) {
        _contacts.value = _contacts.value.map {
            if (it.id == updatedContact.id) updatedContact else it
        }
    }

    fun deleteContact(contact: Contact) {
        _contacts.value = _contacts.value.filter { it.id != contact.id }
    }

    fun toggleFavorite(contact: Contact) {
        _contacts.value = _contacts.value.map {
            if (it.id == contact.id) it.copy(isFavorite = !it.isFavorite) else it
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun getContactById(id: String): Contact? {
        return _contacts.value.find { it.id == id }
    }
}
