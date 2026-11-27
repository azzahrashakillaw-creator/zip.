package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalAppStrings
import com.example.data.ShakillaData
import com.example.data.TokoItem
import com.example.data.TokoVisualType
import com.example.ui.ShakillaUiState
import com.example.ui.TokoOrderStep
import com.example.ui.TokoOrderTracking
import com.example.ui.components.GlossyAeroCard
import com.example.ui.theme.AeroAqua
import com.example.ui.theme.AeroBlue
import com.example.ui.theme.AeroDeep
import com.example.ui.theme.AeroSky
import com.example.ui.theme.CloverDeep
import com.example.ui.theme.CloverGreen
import com.example.ui.theme.CloverMint
import com.example.ui.theme.CloverSoft
import com.example.ui.theme.JuminoPink
import com.example.ui.theme.JuminoPinkBright
import com.example.ui.theme.JuminoPinkDeep
import com.example.ui.theme.JuminoPinkSoft
import com.example.ui.theme.SyamsGold
import com.example.ui.theme.SyamsSun
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.TokoCartEntry
import com.example.data.TokoColorOption
import com.example.data.TokoColorOptions
import com.example.ui.AppTab

@Composable
fun TokoScreen(
    uiState: ShakillaUiState,
    onBuyItem: (TokoItem, TokoColorOption) -> Unit,
    onAddToCart: (TokoItem, TokoColorOption) -> Unit,
    onUpdateCartQuantity: (String, String, Int) -> Unit,
    onRemoveFromCart: (String, String) -> Unit,
    onClearCart: () -> Unit,
    onCheckoutCart: () -> Unit,
    onSelectSmartWatchStrap: (String) -> Unit,
    onClaimSultanBonus: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOrderMap: () -> Unit,
    onDismissOrderMap: () -> Unit,
    onAdvanceOrderStep: () -> Unit,
    onSelectOrderStep: (TokoOrderStep) -> Unit,
    customPhotoBitmap: ImageBitmap? = null,
    onSaveProfilePhotoFromGallery: (Uri) -> Unit = {},
    onSaveProfilePhotoFromCamera: (Bitmap) -> Unit = {},
    onNavigateToTab: (AppTab) -> Unit = {},
    onShowBanner: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    var previewItem by remember { mutableStateOf<TokoItem?>(null) }
    var ar3dItem by remember { mutableStateOf<TokoItem?>(null) }
    var showCartDialog by rememberSaveable { mutableStateOf(false) }
    var showSmaWatCardDialog by rememberSaveable { mutableStateOf(false) }
    var selectedColorsByItemId by remember {
        mutableStateOf(
            ShakillaData.tokoItems.associate { item ->
                val defaultColor = if (item.id == "ketua_smartwatch" &&
                    uiState.smartWatchStrapId == TokoColorOptions.GREEN_SMISKI.id
                ) {
                    TokoColorOptions.GREEN_SMISKI
                } else {
                    item.colorOptions.first()
                }
                item.id to defaultColor
            }
        )
    }

    val totalCartItems = remember(uiState.tokoCart) {
        uiState.tokoCart.sumOf { it.quantity }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlossyAeroCard(accentColor = JuminoPinkBright) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(JuminoPinkBright, CloverMint, AeroSky))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = strings.tokoTitle,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.tokoTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.tokoSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = strings.tokoWalletTitle,
                                    tint = CloverGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (uiState.isVipMember) {
                                            val plan = uiState.vipPlanLabel.ifBlank { "KetuaShakillaVIP" }
                                            "👑 $plan Aktif • Toko: GRATIS BELI!"
                                        } else {
                                            strings.tokoWalletTitle
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = when {
                                            uiState.isInfinityKetuapoins -> "∞ Ketuapoins Infinity"
                                            uiState.sultanBalance == 0L -> "0 Ketuapoins"
                                            else -> "${formatKetuapoins(uiState.sultanBalance)} Ketuapoins"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CloverGreen,
                                        modifier = Modifier.testTag("toko_wallet_balance")
                                    )
                                }
                            }
                            Button(
                                onClick = onClaimSultanBonus,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("claim_sultan_bonus_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddCircle,
                                    contentDescription = "Tambah Saldo +50jt",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+50jt", color = Color.White)
                            }
                        }
                    }

                    if (!uiState.isVipMember && !uiState.isInfinityKetuapoins && uiState.sultanBalance == 0L) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("toko_open_settings_topup_button")
                        ) {
                            Text("Saldo 0? Isi Ketuapoins / Coba KetuaShakillaVIP di Setelan ✨")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showCartDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("open_toko_cart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingCart,
                                contentDescription = "Buka Keranjang Belanja",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Keranjang ($totalCartItems)",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { showSmaWatCardDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .heightIn(min = 50.dp)
                                .testTag("open_ketua_smawat_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Badge,
                                contentDescription = "Akses KetuaSmaWatCard",
                                tint = AeroBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "KetuaSmaWatCard",
                                color = AeroBlue,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            ar3dItem = ShakillaData.tokoItems.firstOrNull {
                                it.id == "ketua_smartwatch"
                            } ?: ShakillaData.tokoItems.first()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("open_toko_ar_3d_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ViewInAr,
                            contentDescription = "Buka AR 3D Koleksi",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🧊 AR 3D: KetuaSmartWatch, Wadah Mahkota, Drone Tikar 📸",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            uiState.activeTokoOrder?.let { order ->
                item(key = "active_order_banner") {
                    ActiveTokoOrderMiniCard(
                        order = order,
                        onOpenMap = onOpenOrderMap
                    )
                }
            }

            items(ShakillaData.tokoItems, key = { it.id }) { item ->
                val ownedCount = uiState.purchasedTokoCounts[item.id] ?: 0
                val canAfford = uiState.isVipMember ||
                    uiState.isInfinityKetuapoins ||
                    uiState.sultanBalance >= item.priceValue
                val chosenColor = selectedColorsByItemId[item.id] ?: item.colorOptions.first()
                TokoItemCard(
                    item = item,
                    selectedColor = chosenColor,
                    ownedCount = ownedCount,
                    canAfford = canAfford,
                    isVipActive = uiState.isVipMember,
                    buyButtonText = strings.tokoBuyButton,
                    ownedBadgeText = strings.tokoOwnedBadge,
                    onSelectColor = { newColor ->
                        selectedColorsByItemId = selectedColorsByItemId + (item.id to newColor)
                        if (item.id == "ketua_smartwatch") {
                            onSelectSmartWatchStrap(newColor.id)
                        }
                    },
                    onAddToCartClick = { onAddToCart(item, chosenColor) },
                    onBuyClick = { onBuyItem(item, chosenColor) },
                    onPreviewClick = { previewItem = item },
                    onOpenAr3dClick = { ar3dItem = item },
                    onOpenSmaWatCardClick = if (item.id == "ketua_smartwatch") {
                        { showSmaWatCardDialog = true }
                    } else null
                )
            }
        }
    }

    if (showCartDialog) {
        TokoCartDialog(
            cartEntries = uiState.tokoCart,
            sultanBalance = uiState.sultanBalance,
            isVipOrInfinity = uiState.isVipMember || uiState.isInfinityKetuapoins,
            onUpdateQuantity = onUpdateCartQuantity,
            onRemoveEntry = onRemoveFromCart,
            onClearCart = onClearCart,
            onCheckout = {
                onCheckoutCart()
                showCartDialog = false
            },
            onDismiss = { showCartDialog = false }
        )
    }

    if (showSmaWatCardDialog) {
        val watchOwnedCount = uiState.purchasedTokoCounts["ketua_smartwatch"] ?: 0
        KetuaSmaWatCardDialog(
            activeStrapId = uiState.smartWatchStrapId,
            watchOwnedCount = watchOwnedCount,
            isVipOrInfinity = uiState.isVipMember || uiState.isInfinityKetuapoins,
            onSelectStrap = { strap ->
                onSelectSmartWatchStrap(strap.id)
                selectedColorsByItemId = selectedColorsByItemId + ("ketua_smartwatch" to strap)
            },
            onAddWatchToCart = {
                val watchItem = ShakillaData.tokoItems.first { it.id == "ketua_smartwatch" }
                val strap = selectedColorsByItemId["ketua_smartwatch"] ?: TokoColorOptions.PINK_CORAL
                onAddToCart(watchItem, strap)
            },
            onDismiss = { showSmaWatCardDialog = false }
        )
    }

    uiState.activeTokoOrder?.takeIf { it.showMapModal }?.let { order ->
        TokoOrderMapDialog(
            order = order,
            onAdvanceStep = onAdvanceOrderStep,
            onSelectStep = onSelectOrderStep,
            onDismiss = onDismissOrderMap
        )
    }

    ar3dItem?.let { selectedAr ->
        Ar3dShowcaseDialog(
            initialItem = selectedAr,
            uiState = uiState,
            onDismiss = { ar3dItem = null }
        )
    }

    previewItem?.let { selectedItem ->
        val chosenColor = selectedColorsByItemId[selectedItem.id] ?: selectedItem.colorOptions.first()
        if (selectedItem.id == "ketua_smartwatch") {
            KetuaSmartWatchPreviewDialog(
                item = selectedItem,
                selectedColor = chosenColor,
                uiState = uiState,
                customPhotoBitmap = customPhotoBitmap,
                onSelectStrap = { newStrap ->
                    selectedColorsByItemId = selectedColorsByItemId + ("ketua_smartwatch" to newStrap)
                    onSelectSmartWatchStrap(newStrap.id)
                },
                onAddToCart = { onAddToCart(selectedItem, chosenColor) },
                onOpenSmaWatCard = {
                    previewItem = null
                    showSmaWatCardDialog = true
                },
                onSaveProfilePhotoFromGallery = onSaveProfilePhotoFromGallery,
                onSaveProfilePhotoFromCamera = onSaveProfilePhotoFromCamera,
                onNavigateToTab = onNavigateToTab,
                onShowBanner = onShowBanner,
                onDismiss = { previewItem = null }
            )
        } else {
            TokoShowcaseDialog(
                item = selectedItem,
                selectedColor = chosenColor,
                uiState = uiState,
                onDismiss = { previewItem = null }
            )
        }
    }
}

@Composable
private fun ActiveTokoOrderMiniCard(
    order: TokoOrderTracking,
    onOpenMap: () -> Unit
) {
    GlossyAeroCard(accentColor = AeroBlue) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🗺️ Pesanan Aktif: ${order.item.emoji} ${order.item.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AeroDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Status: ${order.step.emoji} ${order.step.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = JuminoPink
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onOpenMap,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("open_active_order_map_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Map,
                    contentDescription = "Lihat Peta Pesanan",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lihat Peta", color = Color.White)
            }
        }
    }
}

@Composable
private fun TokoOrderMapDialog(
    order: TokoOrderTracking,
    onAdvanceStep: () -> Unit,
    onSelectStep: (TokoOrderStep) -> Unit,
    onDismiss: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = order.step.routeProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "toko_delivery_progress"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🗺️ Peta Pengiriman Pesanan 🚁",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = JuminoPinkSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildString {
                            append("${order.item.emoji} ${order.item.name}")
                            if (order.colorNote.isNotBlank()) {
                                append("\n🎨 Varian: ${order.colorNote}")
                            }
                            append("\nTujuan: Base Ketua Shakilla (Jl. Cemara No 140)")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = CloverDeep,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // Custom Frutiger Aero Route Map Canvas
                TokoDeliveryMapCanvas(
                    currentStep = order.step,
                    routeProgress = animatedProgress
                )

                // Status Highlight Card
                Surface(
                    color = CloverSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_current_status_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Status Saat Ini: ${order.step.emoji} ${order.step.label}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CloverDeep
                        )
                        Text(
                            text = order.step.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = AeroDeep
                        )
                    }
                }

                // 4 Status Steps: Sedang Dipesan, Sedang Dikemas, Dikirim, Selesai
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TokoOrderStep.entries.forEachIndexed { idx, step ->
                        val isCompletedOrActive = step.ordinal <= order.step.ordinal
                        val isCurrent = step == order.step
                        Surface(
                            color = when {
                                isCurrent -> JuminoPinkSoft
                                isCompletedOrActive -> CloverSoft
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = if (isCurrent) JuminoPinkBright else Color.White,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectStep(step) }
                                .minimumInteractiveComponentSize()
                                .testTag("order_step_${step.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${idx + 1}. ${step.emoji}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = step.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isCurrent) JuminoPinkDeep else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (isCompletedOrActive) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = step.label,
                                        tint = if (isCurrent) JuminoPink else CloverGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (order.step != TokoOrderStep.SELESAI) {
                Button(
                    onClick = onAdvanceStep,
                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("advance_order_step_button")
                ) {
                    Text("Tahap Berikutnya ⚡", color = Color.White)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = JuminoPink),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("finish_order_map_button")
                ) {
                    Text("Pesanan Selesai! 🎉", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup Peta")
            }
        }
    )
}

@Composable
private fun TokoDeliveryMapCanvas(
    currentStep: TokoOrderStep,
    routeProgress: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFDFF7E9), Color(0xFFE0F4FF), Color(0xFFFFE4F3))
                )
            )
            .border(2.dp, AeroSky, RoundedCornerShape(18.dp))
            .testTag("toko_delivery_map_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Taman Semanggi green park block
            drawRoundRect(
                color = Color(0xFFA7F3D0).copy(alpha = 0.72f),
                topLeft = Offset(w * 0.06f, h * 0.50f),
                size = Size(w * 0.34f, h * 0.36f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // Sungai Aero blue ribbon
            val riverPath = Path().apply {
                moveTo(w * 0.56f, 0f)
                cubicTo(w * 0.48f, h * 0.35f, w * 0.72f, h * 0.65f, w * 0.62f, h)
            }
            drawPath(
                path = riverPath,
                color = AeroSky.copy(alpha = 0.42f),
                style = Stroke(width = 22f, cap = StrokeCap.Round)
            )

            // City street grid lines
            val roadColor = Color.White.copy(alpha = 0.85f)
            drawLine(roadColor, Offset(0f, h * 0.28f), Offset(w, h * 0.28f), strokeWidth = 10f)
            drawLine(roadColor, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), strokeWidth = 10f)
            drawLine(roadColor, Offset(w * 0.30f, 0f), Offset(w * 0.30f, h), strokeWidth = 10f)
            drawLine(roadColor, Offset(w * 0.76f, 0f), Offset(w * 0.76f, h), strokeWidth = 10f)

            // Route points: Toko (left) -> Kemas Hub (mid-top) -> Base Jl. Cemara No 140 (right-bottom)
            val startPt = Offset(w * 0.14f, h * 0.70f)
            val midPt = Offset(w * 0.48f, h * 0.30f)
            val endPt = Offset(w * 0.86f, h * 0.66f)

            // Full dashed planned route
            val plannedRoute = Path().apply {
                moveTo(startPt.x, startPt.y)
                lineTo(midPt.x, midPt.y)
                lineTo(endPt.x, endPt.y)
            }
            drawPath(
                path = plannedRoute,
                color = AeroBlue.copy(alpha = 0.45f),
                style = Stroke(
                    width = 7f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            )

            // Current courier position interpolated along Toko -> Hub -> Base
            val courierPt = if (routeProgress <= 0.5f) {
                val t = (routeProgress / 0.5f).coerceIn(0f, 1f)
                Offset(
                    x = startPt.x + (midPt.x - startPt.x) * t,
                    y = startPt.y + (midPt.y - startPt.y) * t
                )
            } else {
                val t = ((routeProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                Offset(
                    x = midPt.x + (endPt.x - midPt.x) * t,
                    y = midPt.y + (endPt.y - midPt.y) * t
                )
            }

            // Completed glowing route segment
            val completedRoute = Path().apply {
                moveTo(startPt.x, startPt.y)
                if (routeProgress > 0.5f) {
                    lineTo(midPt.x, midPt.y)
                }
                lineTo(courierPt.x, courierPt.y)
            }
            drawPath(
                path = completedRoute,
                color = JuminoPinkBright,
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )

            // Waypoint pins (Toko, Kemas, Base)
            drawCircle(color = JuminoPink, radius = 14f, center = startPt)
            drawCircle(color = Color.White, radius = 6f, center = startPt)

            drawCircle(color = SyamsGold, radius = 13f, center = midPt)
            drawCircle(color = Color.White, radius = 5f, center = midPt)

            drawCircle(color = CloverGreen, radius = 15f, center = endPt)
            drawCircle(color = Color.White, radius = 6f, center = endPt)

            // Animated Courier Drone / Package Pin
            drawCircle(
                color = JuminoPinkBright.copy(alpha = 0.28f),
                radius = 28f,
                center = courierPt
            )
            drawCircle(
                color = Color.White,
                radius = 18f,
                center = courierPt
            )
            drawCircle(
                color = AeroBlue,
                radius = 18f,
                center = courierPt,
                style = Stroke(width = 4f)
            )
        }

        // Map labels & landmark chips
        Text(
            text = "🏫 MI Nurul Islam",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = AeroDeep,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )
        Text(
            text = "📦 Hub Kemas",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SyamsGold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        )
        Text(
            text = "🏬 Toko",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = JuminoPinkDeep,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 10.dp)
        )
        Text(
            text = "🏡 Jl. Cemara 140",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = CloverDeep,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 10.dp)
        )

        // Floating Emoji Courier Indicator positioned dynamically using progress
        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wPx = constraints.maxWidth.toFloat()
            val hPx = constraints.maxHeight.toFloat()
            val startX = wPx * 0.14f
            val startY = hPx * 0.70f
            val midX = wPx * 0.48f
            val midY = hPx * 0.30f
            val endX = wPx * 0.86f
            val endY = hPx * 0.66f

            val (cx, cy) = if (routeProgress <= 0.5f) {
                val t = (routeProgress / 0.5f).coerceIn(0f, 1f)
                (startX + (midX - startX) * t) to (startY + (midY - startY) * t)
            } else {
                val t = ((routeProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                (midX + (endX - midX) * t) to (midY + (endY - midY) * t)
            }

            Text(
                text = currentStep.emoji,
                fontSize = 16.sp,
                modifier = Modifier.offset {
                    IntOffset(
                        x = (cx - 18f).roundToInt(),
                        y = (cy - 22f).roundToInt()
                    )
                }
            )
        }
    }
}

@Composable
private fun TokoItemCard(
    item: TokoItem,
    selectedColor: TokoColorOption,
    ownedCount: Int,
    canAfford: Boolean,
    isVipActive: Boolean,
    buyButtonText: String,
    ownedBadgeText: String,
    onSelectColor: (TokoColorOption) -> Unit,
    onAddToCartClick: () -> Unit,
    onBuyClick: () -> Unit,
    onPreviewClick: () -> Unit,
    onOpenAr3dClick: () -> Unit,
    onOpenSmaWatCardClick: (() -> Unit)? = null
) {
    val accent = when (item.visualType) {
        TokoVisualType.KETUA_SMARTWATCH -> Color(selectedColor.colorHex)
        TokoVisualType.DRONE_MINI -> AeroBlue
        TokoVisualType.MAKHOTA_SULTAN_CONTAINER -> SyamsGold
        TokoVisualType.TRANSPARENT_CROWN_CASE -> JuminoPink
        TokoVisualType.TRANSPARENT_DRONE_CASE -> AeroSky
        TokoVisualType.POSTER_PROFIL -> JuminoPinkBright
        TokoVisualType.POSTER_TEMAN -> CloverGreen
        TokoVisualType.POSTER_25_SURAT -> SyamsGold
    }

    GlossyAeroCard(accentColor = accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = item.badge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            if (ownedCount > 0) {
                Surface(
                    color = CloverSoft,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = ownedBadgeText,
                            tint = CloverGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$ownedBadgeText ($ownedCount)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CloverDeep
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onPreviewClick)
                .testTag("showcase_toko_${item.id}")
        ) {
            TokoVisualShowcase(
                visualType = item.visualType,
                selectedColor = selectedColor
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Pilih Warna / Pilih Strap Selector
        Text(
            text = "🎨 ${item.colorSectionLabel}: ${selectedColor.emoji} ${selectedColor.label}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item.colorOptions.forEach { colorOpt ->
                val isSelected = selectedColor.id == colorOpt.id
                val swatchColor = Color(colorOpt.colorHex)
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectColor(colorOpt) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    },
                    label = {
                        Text(
                            text = colorOpt.label,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = swatchColor.copy(alpha = 0.22f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("color_chip_${item.id}_${colorOpt.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isVipActive) {
                    "👑 VIP GRATIS BELI! (Normal: ${item.priceLabel})"
                } else {
                    "💰 Harga: ${item.priceLabel}"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (onOpenSmaWatCardClick != null) {
            Button(
                onClick = onOpenSmaWatCardClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AeroBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("card_access_ketua_smawat_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Contactless,
                    contentDescription = "Akses KetuaSmaWatCard",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🪪 Buka Akses KetuaSmaWatCard ✨",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onPreviewClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("preview_toko_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "Lihat Detail ${item.name}",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (item.id == "ketua_smartwatch") "Preview Watch" else "Lihat Detail",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onOpenAr3dClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("ar_3d_toko_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.ViewInAr,
                    contentDescription = "AR 3D ${item.name}",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("AR 3D 🧊", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onAddToCartClick,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, accent),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("add_to_cart_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddShoppingCart,
                    contentDescription = "Tambahkan ${item.name} ke Keranjang",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "+ Keranjang",
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onBuyClick,
                enabled = canAfford,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("buy_toko_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = "$buyButtonText ${item.name}",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isVipActive -> "Gratis (VIP)"
                        canAfford -> buyButtonText
                        else -> "Saldo Kurang"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TokoVisualShowcase(
    visualType: TokoVisualType,
    selectedColor: TokoColorOption = TokoColorOptions.PINK_CORAL
) {
    when (visualType) {
        TokoVisualType.KETUA_SMARTWATCH -> {
            KetuaSmartWatchShowcase(selectedColor = selectedColor)
        }

        TokoVisualType.DRONE_MINI -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(AeroAqua, CloverSoft)))
                    .border(1.5.dp, Color.White, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "🚁", fontSize = 36.sp)
                    Column {
                        Text(
                            text = "DRONE TIKAR TERBANG",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = AeroDeep
                        )
                        Text(
                            text = "4 Tikar • Palung Mariana 11KM • Harga 10!",
                            style = MaterialTheme.typography.labelMedium,
                            color = CloverDeep
                        )
                    }
                }
            }
        }

        TokoVisualType.MAKHOTA_SULTAN_CONTAINER -> {
            MakhotaSultanContainerShowcase()
        }

        TokoVisualType.TRANSPARENT_CROWN_CASE -> {
            TransparentAcrylicCase(
                title = "WADAH TRANSPARAN ULTAH KE-8 🎂",
                centerEmoji = "👑",
                subLabel = "✨ Happy 8th Birthday Ketua Shakilla! ✨",
                glowColor = JuminoPinkBright
            )
        }

        TokoVisualType.TRANSPARENT_DRONE_CASE -> {
            TransparentAcrylicCase(
                title = "WADAH DRONE TIKAR TRANSPARAN 🫧",
                centerEmoji = "🚁",
                subLabel = "✨ Kubah Akrilik Bening Frutiger Aero ✨",
                glowColor = AeroSky
            )
        }

        TokoVisualType.POSTER_PROFIL -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(JuminoPinkSoft, Color.White, AeroAqua)))
                    .border(2.dp, JuminoPinkBright, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🖼️ POSTER PROFIL KETUA SHAKILLA 👑",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = JuminoPinkDeep
                    )
                    Text(
                        text = "Shakilla Azzahra William • Kelas 2A MI Nurul Islam",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AeroDeep
                    )
                    Text(
                        text = "38 Smiski • Brio LCD RGB • Sultan 6 Mobil • 25 Surat!",
                        style = MaterialTheme.typography.labelSmall,
                        color = CloverDeep
                    )
                }
            }
        }

        TokoVisualType.POSTER_TEMAN -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(CloverSoft, Color.White, JuminoPinkSoft)))
                    .border(2.dp, CloverGreen, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🖼️ POSTER 29 NAMA TEMEN KELAS 2A 👫",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = CloverDeep
                    )
                    Text(
                        text = "1. Shakilla 👑 • 2. Memey 💚 • 3. Aina 💗 • ... • 29. Reyfan 👦",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AeroDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Klik 'Lihat Detail' buat baca semua 29 nama!",
                        style = MaterialTheme.typography.labelSmall,
                        color = JuminoPinkDeep
                    )
                }
            }
        }

        TokoVisualType.POSTER_25_SURAT -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(SyamsSun, Color.White, CloverSoft)))
                    .border(2.dp, SyamsGold, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "📜 HAFALAN 25 SURAT FIX KETUA SHAKILLA ⛰️",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = SyamsGold
                    )
                    Text(
                        text = "1. An-Nas → 23. Asy-Syams ☀️ → 24. Al-Fatihah → 25. Al-Balad ⛰️",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CloverDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Klik 'Lihat Detail' buat lihat daftar 25 Surat lengkap!",
                        style = MaterialTheme.typography.labelSmall,
                        color = AeroDeep
                    )
                }
            }
        }
    }
}

@Composable
private fun MakhotaSultanContainerShowcase() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(122.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SyamsSun,
                        Color.White.copy(alpha = 0.92f),
                        JuminoPinkSoft,
                        AeroAqua
                    )
                )
            )
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(listOf(SyamsGold, JuminoPinkBright, CloverMint)),
                shape = RoundedCornerShape(18.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Outer Sultan gold container body
            drawRoundRect(
                color = SyamsGold.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.10f, h * 0.14f),
                size = Size(w * 0.80f, h * 0.72f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = SyamsGold,
                topLeft = Offset(w * 0.10f, h * 0.14f),
                size = Size(w * 0.80f, h * 0.72f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 4f)
            )
            // Glossy container lid reflection
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(w * 0.16f, h * 0.20f),
                end = Offset(w * 0.34f, h * 0.80f),
                strokeWidth = 7f
            )
            // Golden Sultan clasp latch in front
            drawRoundRect(
                color = SyamsGold,
                topLeft = Offset(w * 0.44f, h * 0.76f),
                size = Size(w * 0.12f, h * 0.12f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "✨ MAKHOTA SULTAN CONTAINER 📦 ✨",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = SyamsGold
            )
            Text(text = "👑📦💎", fontSize = 32.sp)
            Text(
                text = "Brankas Kaca & Emas Mahkota Ketua Shakilla",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = AeroDeep
            )
        }
    }
}

@Composable
private fun TransparentAcrylicCase(
    title: String,
    centerEmoji: String,
    subLabel: String,
    glowColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        glowColor.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.65f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(Color.White, glowColor.copy(alpha = 0.6f), Color.White)),
                shape = RoundedCornerShape(18.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Transparent acrylic box frame + diagonal glass sheen
            drawRoundRect(
                color = Color.White.copy(alpha = 0.72f),
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.72f, h * 0.72f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.75f),
                start = Offset(w * 0.20f, h * 0.22f),
                end = Offset(w * 0.34f, h * 0.78f),
                strokeWidth = 6f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.50f),
                start = Offset(w * 0.26f, h * 0.22f),
                end = Offset(w * 0.38f, h * 0.78f),
                strokeWidth = 3f
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = AeroDeep
            )
            Text(text = centerEmoji, fontSize = 36.sp)
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = JuminoPinkDeep
            )
        }
    }
}

@Composable
private fun KetuaSmartWatchShowcase(selectedColor: TokoColorOption) {
    val strapColor = Color(selectedColor.colorHex)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        strapColor.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.92f),
                        AeroAqua
                    )
                )
            )
            .border(2.dp, strapColor, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Smartwatch with custom Pink Coral / Green Smiski strap & user's Smiski Sultan artwork face
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Top & Bottom Watch Straps
                    drawRoundRect(
                        color = strapColor,
                        topLeft = Offset(w * 0.30f, h * 0.02f),
                        size = Size(w * 0.40f, h * 0.96f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    // Watch body bezel
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(w * 0.14f, h * 0.16f),
                        size = Size(w * 0.72f, h * 0.68f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.ketua_smartwatch_art),
                    contentDescription = "Tampilan KetuaSmartWatch Sultan Smiski",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, Color.White, RoundedCornerShape(14.dp))
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⌚ KETUA SMARTWATCH",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = AeroDeep
                )
                Text(
                    text = "Strap: ${selectedColor.emoji} ${selectedColor.label}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedColor.id == TokoColorOptions.GREEN_SMISKI.id) CloverDeep else JuminoPinkDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AeroBlue.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "👆 Klik: Teman, Profil, Kamera, Games & Wallpaper!",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AeroBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TokoCartDialog(
    cartEntries: List<TokoCartEntry>,
    sultanBalance: Long,
    isVipOrInfinity: Boolean,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemoveEntry: (String, String) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: () -> Unit,
    onDismiss: () -> Unit
) {
    val catalogById = remember { ShakillaData.tokoItems.associateBy { it.id } }
    val resolvedRows = remember(cartEntries) {
        cartEntries.mapNotNull { entry ->
            catalogById[entry.itemId]?.let { entry to it }
        }
    }
    val totalPrice = remember(resolvedRows) {
        resolvedRows.sumOf { (entry, item) -> item.priceValue * entry.quantity }
    }
    val totalCount = remember(resolvedRows) {
        resolvedRows.sumOf { it.first.quantity }
    }
    val canCheckout = resolvedRows.isNotEmpty() && (isVipOrInfinity || sultanBalance >= totalPrice)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🛒 Keranjang ($totalCount)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                if (resolvedRows.isNotEmpty()) {
                    TextButton(onClick = onClearCart) {
                        Text("Kosongkan", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (resolvedRows.isEmpty()) {
                    Surface(
                        color = JuminoPinkSoft.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Keranjang masih kosong nih! 🛍️\nPilih warna favorit lalu klik \"+ Keranjang\" di produk mana saja!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    resolvedRows.forEach { (entry, item) ->
                        val swatch = Color(entry.colorHex)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, swatch.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cart_row_${entry.itemId}_${entry.colorId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = item.emoji, fontSize = 22.sp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch)
                                            )
                                            Text(
                                                text = "Warna: ${entry.colorLabel} • ${item.priceLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onRemoveEntry(entry.itemId, entry.colorId) },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Hapus dari keranjang",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onUpdateQuantity(entry.itemId, entry.colorId, -1) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Kurangi", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "${entry.quantity}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                    OutlinedButton(
                                        onClick = { onUpdateQuantity(entry.itemId, entry.colorId, 1) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Tambah", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CloverSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isVipOrInfinity) {
                                    "Total Bayar: 👑 GRATIS (VIP / Infinity!)"
                                } else {
                                    "Total Bayar: Rp ${formatKetuapoins(totalPrice)} Ketuapoins"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CloverDeep
                            )
                            if (!canCheckout) {
                                Text(
                                    text = "Saldo kurang! Klik +50jt atau aktifkan VIP di Setelan.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (resolvedRows.isNotEmpty()) {
                Button(
                    onClick = onCheckout,
                    enabled = canCheckout,
                    colors = ButtonDefaults.buttonColors(containerColor = CloverGreen),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("checkout_cart_button")
                ) {
                    Text(
                        text = if (isVipOrInfinity) "Checkout VIP Gratis ✨" else "Checkout Semua 🛍️",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun KetuaSmaWatCardDialog(
    activeStrapId: String,
    watchOwnedCount: Int,
    isVipOrInfinity: Boolean,
    onSelectStrap: (TokoColorOption) -> Unit,
    onAddWatchToCart: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeStrap = if (activeStrapId == TokoColorOptions.GREEN_SMISKI.id) {
        TokoColorOptions.GREEN_SMISKI
    } else {
        TokoColorOptions.PINK_CORAL
    }
    val strapColor = Color(activeStrap.colorHex)
    val isUnlocked = watchOwnedCount > 0 || isVipOrInfinity
    var scanCount by rememberSaveable { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🪪 Akses KetuaSmaWatCard ⌚",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Digital NFC Access Card Preview
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        strapColor,
                                        AeroBlue,
                                        if (activeStrap.id == TokoColorOptions.GREEN_SMISKI.id) CloverMint else JuminoPinkBright
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "KetuaSmaWatCard 👑",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Filled.Contactless,
                                    contentDescription = "NFC Akses KetuaSmartWatch",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "Pemilik: Ketua Shakilla Azzahra William",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Strap Aktif: ${activeStrap.emoji} ${activeStrap.label}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = if (isUnlocked) {
                                        "✅ AKSES SULTAN AKTIF • Scan #$scanCount"
                                    } else {
                                        "🔒 Mode Preview — Tambah KetuaSmartWatch ke keranjang buat aktivasi penuh!"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Strap Picker (Pink Coral & Green Smiski)
                Text(
                    text = "🎨 Pilih Strap KetuaSmartWatch:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TokoColorOptions.smartWatchStraps.forEach { strap ->
                        val selected = strap.id == activeStrap.id
                        val chipColor = Color(strap.colorHex)
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectStrap(strap) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(chipColor)
                                )
                            },
                            label = { Text(strap.label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("smawat_strap_${strap.id}")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AeroAqua.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🔑 Izin Akses KetuaSmaWatCard:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = AeroDeep
                        )
                        Text(
                            text = "• Gerbang Gedung Juminocore Kelas 2A 🏫\n" +
                                "• Garasi 6 Mobil Sultan & Honda Brio RGB 🚗\n" +
                                "• Kendali Drone Tikar & Palung Mariana 🚁\n" +
                                "• Brankas Hafalan 25 Surat & Makhota Sultan 👑",
                            style = MaterialTheme.typography.bodySmall,
                            color = AeroDeep
                        )
                    }
                }

                Button(
                    onClick = { scanCount += 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = strapColor),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tap_smawat_card_scan_btn")
                ) {
                    Icon(Icons.Filled.Watch, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (scanCount == 0) "📡 Tap & Cek Sinyal KetuaSmaWatCard" else "✅ Sinyal Valid! Tap Lagi (#$scanCount)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (watchOwnedCount == 0) {
                    OutlinedButton(
                        onClick = {
                            onAddWatchToCart()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("🛒 Tambah KetuaSmartWatch (${activeStrap.label}) ke Keranjang")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup ✨")
            }
        }
    )
}

@Composable
private fun TokoShowcaseDialog(
    item: TokoItem,
    selectedColor: TokoColorOption,
    uiState: ShakillaUiState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${item.emoji} ${item.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TokoVisualShowcase(
                    visualType = item.visualType,
                    selectedColor = selectedColor
                )
                Text(
                    text = "Harga: ${item.priceLabel} • Pilihan: ${selectedColor.emoji} ${selectedColor.label}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CloverGreen
                )
                when (item.visualType) {
                    TokoVisualType.KETUA_SMARTWATCH -> {
                        Text(
                            text = "• Nama Produk: KetuaSmartWatch ⌚✨\n" +
                                "• Akses Kartu: KetuaSmaWatCard (NFC Pintar Juminocore 🪪)\n" +
                                "• Pilihan Strap: Pink Coral 🩷🌸 & Green Smiski 💚🧚‍♀️\n" +
                                "• Strap Dipilih: ${selectedColor.emoji} ${selectedColor.label}\n" +
                                "• Fitur: Tap akses Gedung Juminocore, Garasi 6 Mobil, Drone Tikar & Mode 25 Surat!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TokoVisualType.POSTER_PROFIL -> {
                        Text(
                            text = "• Nama: ${uiState.profile.bioNickname}\n" +
                                "• Sekolah: ${uiState.profile.bioSchool}\n" +
                                "• Suka: ${uiState.profile.bioHobbies}\n" +
                                "• Warna Fav: ${uiState.profile.bioFavoriteColors}\n" +
                                "• Gadget: ${uiState.profile.bioDevice}\n" +
                                "• Makan & Minum: ${uiState.profile.bioFoodDrink}\n" +
                                "• Motto: ${uiState.profile.bioMotto}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TokoVisualType.POSTER_TEMAN -> {
                        ShakillaData.classmates2A.forEach { mate ->
                            Text(
                                text = "${mate.number}. ${mate.name} ${mate.emoji} — ${mate.biodataNote}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    TokoVisualType.POSTER_25_SURAT -> {
                        ShakillaData.surahList.forEach { surah ->
                            Text(
                                text = "${surah.number}. ${surah.name} ${surah.emoji} (${surah.meaning})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    TokoVisualType.MAKHOTA_SULTAN_CONTAINER -> {
                        Text(
                            text = "• Nama Produk: Makhota Sultan Container 👑📦\n" +
                                "• Material: Kaca Kristal Frutiger Aero + Bingkai Emas Sultan\n" +
                                "• Isi: Dudukan beludru pink-ijo untuk Mahkota Ketua Shakilla & permata koleksi\n" +
                                "• Keunggulan: Anti-debu, kunci pintar Juminocore, dan bisa dilihat dalam mode AR 3D!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    else -> {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup ✨")
            }
        }
    )
}

private fun formatKetuapoins(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return formatter.format(amount)
}
