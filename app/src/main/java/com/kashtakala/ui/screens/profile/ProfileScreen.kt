package com.kashtakala.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.di.AppViewModelFactory
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.model.CarpenterProfile
import com.kashtakala.viewmodel.ProfileViewModel

@Composable
fun ProfileRoute() {
    val vm: ProfileViewModel = viewModel(factory = AppViewModelFactory(LocalAppContainer.current))
    val profile by vm.profile.collectAsStateWithLifecycle()
    val dark by vm.darkTheme.collectAsStateWithLifecycle()
    ProfileScreen(
        profile = profile,
        darkTheme = dark,
        onSave = vm::persist,
        onDarkToggle = vm::setDarkTheme,
    )
}

@Composable
private fun ProfileScreen(
    profile: CarpenterProfile,
    darkTheme: Boolean,
    onSave: (CarpenterProfile) -> Unit,
    onDarkToggle: (Boolean) -> Unit,
) {
    var name by remember(profile) { mutableStateOf(profile.fullName) }
    var shop by remember(profile) { mutableStateOf(profile.shopName) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    var location by remember(profile) { mutableStateOf(profile.location) }
    var yearsText by remember(profile) { mutableStateOf(profile.yearsExperience.toString()) }

    Surface(color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 26.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text("Profile & polish", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Kashta-Kala honours your lineage — personalize your storefront touchpoints.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Craftsperson") })
                        OutlinedTextField(shop, { shop = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Studio / shop") })
                        OutlinedTextField(phone, { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Phone") })
                        OutlinedTextField(location, { location = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Location") })
                        OutlinedTextField(
                            yearsText,
                            { yearsText = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Years forging furniture") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val yrs = yearsText.toIntOrNull() ?: profile.yearsExperience
                                onSave(
                                    CarpenterProfile(
                                        fullName = name,
                                        shopName = shop,
                                        phone = phone,
                                        location = location,
                                        yearsExperience = yrs,
                                    ),
                                )
                            },
                        ) { Text("Save profile blueprint") }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Ambient dark kiln", style = MaterialTheme.typography.titleSmall)
                                Text("Optimised for fabrication floors", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = darkTheme, onCheckedChange = onDarkToggle)
                        }
                    }
                }
            }
        }
    }
}
