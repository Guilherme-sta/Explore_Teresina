package br.edu.ifpi.exploreteresina

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch

private data class WelcomeSlide(val image: Int, val title: String, val description: String)

private val welcomeSlides = listOf(
    WelcomeSlide(R.drawable.ponte_estaiada, "Descubra a cidade verde", "Comece sua visita pelos lugares que contam a história de Teresina."),
    WelcomeSlide(R.drawable.encontro_dos_rios, "Explore no seu ritmo", "Encontre parques, espaços culturais e pontos turísticos no mapa."),
    WelcomeSlide(R.drawable.theatro_quatro_de_setembro, "Guarde seus favoritos", "Salve os lugares que você quer visitar e acesse sua lista quando precisar."),
)

@Composable
internal fun OnboardingScreen(onComplete: () -> Unit) {
    val pager = rememberPagerState(pageCount = { welcomeSlides.size })
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(Color(0xFFF7F5FE))) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                val slide = welcomeSlides[page]
                Box(Modifier.fillMaxSize()) {
                    Image(painterResource(slide.image), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x220E0920), Color(0x110E0920), Color(0xE80E0920)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(start = 24.dp, end = 24.dp, bottom = 64.dp)) {
                        Text(slide.title, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(10.dp))
                        Text(slide.description, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Row(Modifier.align(Alignment.TopStart).padding(start = 22.dp, top = 38.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.app_logo), contentDescription = "Explore Teresina", modifier = Modifier.size(48.dp).clip(CircleShape))
                Text("Explore Teresina", Modifier.padding(start = 10.dp), color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            }
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                welcomeSlides.indices.forEach { index ->
                    Box(Modifier.size(if (pager.currentPage == index) 23.dp else 8.dp, 8.dp).clip(RoundedCornerShape(8.dp)).background(if (pager.currentPage == index) Color.White else Color(0x99FFFFFF)))
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp)) {
            Button(
                onClick = {
                    if (pager.currentPage == welcomeSlides.lastIndex) onComplete()
                    else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(28.dp),
            ) {
                Text(if (pager.currentPage == welcomeSlides.lastIndex) "Começar" else "Continuar", fontWeight = FontWeight.Bold)
            }
        }
    }
}
