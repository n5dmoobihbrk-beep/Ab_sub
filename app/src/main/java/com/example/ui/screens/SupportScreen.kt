package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CurrencyMode
import com.example.data.model.DigitalProduct
import com.example.data.model.ProductCatalog
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun SupportScreen(
    favoriteProducts: List<DigitalProduct>,
    currencyMode: CurrencyMode,
    onOpenProduct: (String) -> Unit,
    onNotifyMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun openExternalUrl(url: String, fallbackMessage: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            onNotifyMessage(fallbackMessage)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "الدعم والضمان والمفضلة",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Saved Favorites Shelf
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "الباقات المحفوظة في المفضلة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (favoriteProducts.isEmpty()) {
                            Text(
                                text = "لم تقم بحفظ أي باقة بعد. اضغط على أيقونة القلب بجانب Canva Pro أو Gemini Pro لحفظها هنا.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            favoriteProducts.forEach { product ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("saved_favorite_${product.id}")
                                        .clickable { onOpenProduct(product.id) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = product.name,
                                                fontFamily = PlusJakartaFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = product.subtitleAr,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = product.startingPlan.formattedPrice(currencyMode),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Direct Channels
            item {
                Text(
                    text = "قنوات التواصل الرسمية",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                SupportActionCard(
                    icon = Icons.Filled.PhotoCamera,
                    title = "صفحة إنستغرام الرسمية (${ProductCatalog.INSTAGRAM_HANDLE})",
                    subtitle = "تابع العروض وتواصل معنا مباشرة عبر إنستغرام",
                    tag = "support_instagram_button",
                    onClick = {
                        openExternalUrl(
                            ProductCatalog.INSTAGRAM_URL,
                            "تعذر فتح إنستغرام على هذا الجهاز"
                        )
                    }
                )
            }

            item {
                SupportActionCard(
                    icon = Icons.Filled.Public,
                    title = "صفحة فيسبوك الرسمية (Ab_sub)",
                    subtitle = "تواصل معنا وتابع أحدث الباقات على فيسبوك",
                    tag = "support_facebook_button",
                    onClick = {
                        openExternalUrl(
                            ProductCatalog.FACEBOOK_URL,
                            "تعذر فتح فيسبوك على هذا الجهاز"
                        )
                    }
                )
            }

            item {
                SupportActionCard(
                    icon = Icons.Filled.Language,
                    title = "زيارة صفحة Ab_sub الرسمية",
                    subtitle = "absub-creative-pro-hub.lovable.app",
                    tag = "support_web_button",
                    onClick = {
                        openExternalUrl(
                            ProductCatalog.LANDING_PAGE_URL,
                            "تعذر فتح المتصفح على هذا الجهاز"
                        )
                    }
                )
            }

            item {
                SupportActionCard(
                    icon = Icons.Filled.SupportAgent,
                    title = "مراسلة الدعم الفني عبر البريد",
                    subtitle = "الرد السريع خلال دقائق طوال اليوم",
                    tag = "support_email_button",
                    onClick = {
                        try {
                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:support@absub.store")
                                putExtra(Intent.EXTRA_SUBJECT, "استفسار حول اشتراكات Ab_sub")
                            }
                            context.startActivity(mailIntent)
                        } catch (_: Exception) {
                            onNotifyMessage("تواصل معنا عبر support@absub.store")
                        }
                    }
                )
            }

            // Guarantee Policy
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldSuccess
                            )
                            Text(
                                text = "سياسة الضمان الذهبي في Ab_sub",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "• تفعيل آمن 100% على بريدك الشخصي بدون أي كلمات مرور.\n• ضمان كامل طوال مدة الاشتراك المختارة (شهر / 6 أشهر / سنة).\n• تعويض أو إعادة تفعيل فوري في حال حدوث أي خلل تقني.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "فتح",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
