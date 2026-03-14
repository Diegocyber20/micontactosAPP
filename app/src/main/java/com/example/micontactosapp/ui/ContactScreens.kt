package com.example.micontactosapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.micontactosapp.model.Contact
import com.example.micontactosapp.viewmodel.ContactViewModel
import com.example.micontactosapp.viewmodel.SortOrder
import com.example.micontactosapp.util.Validator
import androidx.compose.foundation.text.KeyboardOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    viewModel: ContactViewModel,
    onAddContact: () -> Unit,
    onEditContact: (String) -> Unit,
    onGoToFavorites: () -> Unit
) {
    val contacts by viewModel.filteredContacts.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Mis Contactos")
                        Text(
                            text = "${contacts.size} contactos",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onGoToFavorites) {
                        Icon(Icons.Default.Favorite, contentDescription = "Favoritos", tint = Color.Red)
                    }
                    var showMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Ordenar")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Ordenar por Nombre") },
                            onClick = { 
                                viewModel.setSortOrder(SortOrder.NAME)
                                showMenu = false 
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Ordenar por Fecha") },
                            onClick = { 
                                viewModel.setSortOrder(SortOrder.DATE)
                                showMenu = false 
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddContact) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Contacto")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                placeholder = { Text("Buscar contacto...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )
            
            LazyColumn {
                items(contacts) { contact ->
                    ContactItem(
                        contact = contact,
                        onEdit = { onEditContact(contact.id) },
                        onFavoriteToggle = { viewModel.toggleFavorite(contact) },
                        onDelete = { viewModel.deleteContact(contact) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteListScreen(
    viewModel: ContactViewModel,
    onBack: () -> Unit,
    onEditContact: (String) -> Unit
) {
    val contacts by viewModel.filteredContacts.collectAsState(initial = emptyList())
    val favorites = contacts.filter { it.isFavorite }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos (${favorites.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(favorites) { contact ->
                ContactItem(
                    contact = contact,
                    onEdit = { onEditContact(contact.id) },
                    onFavoriteToggle = { viewModel.toggleFavorite(contact) },
                    onDelete = { viewModel.deleteContact(contact) }
                )
            }
        }
    }
}

@Composable
fun ContactItem(
    contact: Contact,
    onEdit: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onDelete: () -> Unit
) {
    ListItem(
        modifier = Modifier.clickable { onEdit() },
        headlineContent = { Text(contact.name) },
        supportingContent = { 
            Column {
                Text(contact.phone)
                Text(contact.email, style = MaterialTheme.typography.bodySmall)
            }
        },
        leadingContent = {
            Icon(Icons.Default.Person, contentDescription = null)
        },
        trailingContent = {
            Row {
                IconButton(onClick = onFavoriteToggle) {
                    Icon(
                        if (contact.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (contact.isFavorite) Color.Red else Color.Gray
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray)
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    viewModel: ContactViewModel,
    contactId: String?,
    onBack: () -> Unit
) {
    val contact = contactId?.let { viewModel.getContactById(it) }
    
    var name by remember { mutableStateOf(contact?.name ?: "") }
    var phone by remember { mutableStateOf(contact?.phone ?: "") }
    var email by remember { mutableStateOf(contact?.email ?: "") }
    var address by remember { mutableStateOf(contact?.address ?: "") }
    
    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (contactId == null) "Nuevo Contacto" else "Editar Contacto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        nameError = name.isBlank()
                        phoneError = !Validator.isValidPhone(phone)
                        emailError = !Validator.isValidEmail(email)

                        if (!nameError && !phoneError && !emailError) {
                            if (contact == null) {
                                viewModel.addContact(Contact(name = name, phone = phone, email = email, address = address))
                            } else {
                                viewModel.updateContact(contact.copy(name = name, phone = phone, email = email, address = address))
                            }
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
                isError = nameError,
                supportingText = { if (nameError) Text("El nombre es requerido") }
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; phoneError = false },
                label = { Text("Teléfono") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = phoneError,
                supportingText = { if (phoneError) Text("Teléfono inválido") }
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; emailError = false },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = emailError,
                supportingText = { if (emailError) Text("Email inválido") }
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
