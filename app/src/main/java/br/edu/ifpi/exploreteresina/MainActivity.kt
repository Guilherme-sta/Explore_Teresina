package br.edu.ifpi.exploreteresina

import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.Bundle
import java.io.ByteArrayOutputStream
import java.io.ByteArrayInputStream
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.SetOptions

private val Purple = Color(0xFF6A2BD9)
private val DarkPurple = Color(0xFF4A1BA8)
private val Canvas = Color(0xFFF7F5FE)
private val Ink = Color(0xFF1E1B2E)
private val Muted = Color(0xFF6B6880)
private val Jakarta = FontFamily(Font(R.font.plus_jakarta_sans))
private data class Place(val id:String,val name:String,val category:String,val description:String,val address:String,val lat:Double,val lng:Double,val photo:String,val hours:String="Não informado",val fee:String="Gratuito",val featured:Boolean=false)
private val places = listOf(
 Place("ponte-estaiada","Ponte Estaiada","Ponto turístico","Cartão-postal de Teresina sobre o rio Poti, com mirante no alto do mastro.","Av. Padre Humberto Pietrogrande, Teresina - PI",-5.0696708,-42.8018048,"ponte_estaiada","Mirante: ter a sex, 9h às 18h; sáb, dom e feriados, 9h às 19h",featured=true),
 Place("encontro-dos-rios","Parque Ambiental Encontro dos Rios","Natureza","Área de visitação no encontro dos rios Poti e Parnaíba.","Bairro Poti Velho, Teresina - PI",-5.0352634,-42.8391849,"encontro_dos_rios","Diariamente, 9h às 19h",featured=true),
 Place("parque-lagoas-do-norte","Parque Lagoas do Norte","Natureza","Parque urbano com lagoas, áreas de lazer e espaços esportivos.","Av. Boa Esperança, Matadouro, Teresina - PI",-5.0643412,-42.8345685,"parque_lagoas_do_norte","Diariamente, aberto o dia todo"),
 Place("zoobotanico-teresina","Zoobotânico de Teresina","Natureza","Bioparque com fauna, trilhas e áreas de lazer e esporte.","Av. Presidente Kennedy, s/n, Morros, Teresina - PI",-5.0381208,-42.7768648,"zoobotanico_teresina","Qua a dom, 7h às 21h (animais até 17h)",fee="R$ 10,00 (meia R$ 5,00)"),
 Place("parque-potycabana","Potycabana Park","Lazer","Parque urbano para atividades ao ar livre e convivência.","Av. Raul Lopes, s/n, Noivos, Teresina - PI",-5.0855475,-42.7913849,"parque_potycabana","Diariamente, 5h às 22h",featured=true),
 Place("mercado-mafua","Mercado Público Augusto Ferro (Mercado do Mafuá)","Lazer","Um dos mercados mais antigos de Teresina, com comidas típicas.","Rua Gabriel Ferreira, Mafuá, Teresina - PI",-5.0798505,-42.8158632,"mercado_mafua","Seg a sáb, 6h às 13h; dom, 6h às 12h"),
 Place("palacio-de-karnak","Palácio de Karnak","História","Sede do governo estadual, com salões históricos em mármore.","Av. Antonino Freire, 1450, Centro, Teresina - PI",-5.0911378,-42.8115877,"palacio_de_karnak","Seg a sex, 10h às 18h",featured=true),
 Place("museu-do-piaui","Museu do Piauí","História","Museu dedicado à preservação da história e da cultura piauiense.","Rua Areolino de Abreu, 900, Centro, Teresina - PI",-5.0898544,-42.8175118,"museu_do_piaui","Ter a sex, 8h às 17h; sáb e dom, 8h às 12h",fee="R$ 5,00",featured=true),
 Place("estacao-ferroviaria-teresina","Estação Ferroviária de Teresina","História","Antiga Estação Frei Serafim, tombada e restaurada.","Av. Miguel Rosa, 2885, Cabral, Teresina - PI",-5.0846118,-42.8039049,"estacao_ferroviaria_teresina","Seg a sáb, 6h às 19h"),
 Place("theatro-quatro-de-setembro","Theatro 4 de Setembro","Cultura","Espaço tradicional de apresentações artísticas em Teresina.","Praça Pedro II, Centro, Teresina - PI",-5.0912447,-42.8133934,"theatro_quatro_de_setembro","Visitas guiadas e conforme a programação",fee="Visita gratuita; espetáculos variam",featured=true),
 Place("teatro-do-boi","Teatro do Boi","Cultura","Teatro com programação de música e peças no antigo matadouro.","Rua Rui Barbosa, 339, Matadouro, Teresina - PI",-5.0682760,-42.8279239,"teatro_do_boi","Seg a sex, 8h às 18h; sáb, 9h às 13h",fee="Conforme o evento"),
 Place("central-artesanato","Central de Artesanato Mestre Dezinho","Artesanato","Espaço de valorização do artesanato e da produção local.","Praça Pedro II, Centro, Teresina - PI",-5.0923067,-42.8126585,"central_artesanato","Seg a sex, 8h às 18h; sáb, 8h às 13h"), Place("matriz-fatima-santos-francisco-jacinta","Matriz Nossa Senhora de Fátima e Santos Francisco e Jacinta","Ponto turístico","Igreja matriz da paróquia de Fátima, na Praça Dom Avelar.","Praça Dom Avelar, Fátima, Teresina - PI",-5.0032020,-42.8325056,"matriz_fatima_santos_francisco_jacinta","Missas: ter a sáb, 18h; dom, 8h e 19h"),
 Place("paroquia-santa-edwiges","Paróquia de Santa Edwiges","Ponto turístico","Paróquia da zona Sul vinculada à Arquidiocese de Teresina.","Zona Sul, Teresina - PI",-5.1507690,-42.7562620,"paroquia_santa_edwiges","Conforme os horários de missa da paróquia"),
 Place("mercado-renascenca","Mercado Público (Renascença)","Lazer","Mercado da zona Sudeste com frutas, verduras e carnes.","Rua Dr. Pedro Teixeira, s/n, Renascença II, Teresina - PI",-5.0992992,-42.7416013,"mercado_renascenca","Diariamente, 6h às 13h"),
 Place("mercado-parque-piaui","Mercado Público do Parque Piauí","Lazer","Centro de abastecimento da zona Sul, com restaurantes e feira.","Quadra 35, Parque Piauí, Teresina - PI",-5.1429396,-42.7890310,"mercado_parque_piaui","Seg a sex, 8h às 18h; sáb e dom, 5h às 14h"),
 Place("museu-dom-avelar","Museu Dom Avelar Brandão Vilela","História","Acervo de numismática, paleontologia, arqueologia e arte.","Rua Poeta Domingos Fonseca, 1249, Cristo Rei, Teresina - PI",-5.1011857,-42.7916183,"museu_dom_avelar","Ter a sex, 9h às 12h e 13h30 às 17h; sáb, 9h às 12h",fee="R$ 4,00 (meia R$ 2,00)"),
 Place("centro-cultural-efata","Centro Cultural Efatá (Auditório)","Cultura","Centro cultural com auditório para eventos.","Rua Barras, s/n, Memorare, Teresina - PI",-5.0446021,-42.8168742,"centro_cultural_efata","Conforme a programação de eventos",fee="Conforme o evento"),
 Place("teatro-joao-paulo-ii","Teatro João Paulo II","Cultura","Teatro-escola municipal com oficinas e espetáculos.","Av. Joaquim Nélson, 1885, Redonda, Teresina - PI",-5.0961779,-42.7526025,"teatro_joao_paulo_ii","Seg a sex, 9h às 18h",fee="Conforme o evento"),
 Place("cooperart-poty","Cooperart Poty (com mini museu)","Artesanato","Cooperativa de ceramistas com loja e memorial da cerâmica.","Rua Desembargador Flávio Furtado, s/n, Poti Velho, Teresina - PI",-5.0366871,-42.8323137,"cooperart_poty","Diariamente, 8h às 20h"),
 Place("casa-do-cantador","Casa do Cantador","Artesanato","Espaço dedicado a violeiros, repentistas e poetas populares.","Rua Lúcia, 1419, Vermelha, Teresina - PI",-5.1057755,-42.8130971,"casa_do_cantador","Seg a sex, 8h às 18h")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FirebaseGate() }
    }
}

@Composable
private fun FirebaseGate() {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }
    var onboardingComplete by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        onboardingComplete = context.getSharedPreferences("explore_teresina", android.content.Context.MODE_PRIVATE)
            .getBoolean("onboarding_complete", false)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            user = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    when (onboardingComplete) {
        null -> Box(Modifier.fillMaxSize().background(Canvas), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Purple) }
        false -> OnboardingScreen {
            context.getSharedPreferences("explore_teresina", android.content.Context.MODE_PRIVATE)
                .edit().putBoolean("onboarding_complete", true).apply()
            onboardingComplete = true
        }
        true -> {
            val signedInUser = user
            if (signedInUser == null) AuthScreen(auth)
            else AuthenticatedApp(signedInUser, auth, db)
        }
    }
}

@Composable
private fun AuthenticatedApp(user: FirebaseUser, auth: FirebaseAuth, db: FirebaseFirestore) {
    var visiblePlaces by remember { mutableStateOf(places) }
    var favoriteIds by remember(user.uid) { mutableStateOf(emptySet<String>()) }
    var profileData by remember(user.uid) { mutableStateOf<Map<String, Any?>>(emptyMap()) }

    DisposableEffect(user.uid) {
        val profile = mapOf(
            "name" to (user.displayName ?: ""),
            "email" to (user.email ?: ""),
            "photoUrl" to (user.photoUrl?.toString() ?: ""),
            "lastLoginAt" to FieldValue.serverTimestamp(),
        )
        db.collection("users").document(user.uid).set(profile, SetOptions.merge())

        val placesListener = db.collection("tourist_spots")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val stored = snapshot.documents
                        .filter { it.getBoolean("isActive") != false }
                        .map { document -> placeFromDocument(document) }
                    val storedIds = stored.map { it.id }.toSet()
                    visiblePlaces = stored + places.filterNot { it.id in storedIds }
                }
            }
        val favoritesListener = db.collection("users")
            .document(user.uid)
            .collection("favorites")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    favoriteIds = snapshot.documents.map { it.id }.toSet()
                }
            }
        val profileListener = db.collection("users").document(user.uid)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    profileData = snapshot.data.orEmpty() + ("photoBytes" to snapshot.getBlob("photo")?.toBytes())
                }
            }

        onDispose {
            placesListener.remove()
            favoritesListener.remove()
            profileListener.remove()
        }
    }

    fun updateFavorites(nextIds: Set<String>) {
        val collection = db.collection("users").document(user.uid).collection("favorites")
        (nextIds - favoriteIds).forEach { id ->
            visiblePlaces.firstOrNull { it.id == id }?.let { place ->
                collection.document(id).set(
                    mapOf(
                        "name" to place.name,
                        "category" to place.category,
                        "address" to place.address,
                        "description" to place.description,
                        "openingHours" to place.hours,
                        "entryFee" to place.fee,
                        "latitude" to place.lat,
                        "longitude" to place.lng,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
        }
        (favoriteIds - nextIds).forEach { id -> collection.document(id).delete() }
    }

    ExploreApp(
        user = user,
        spots = visiblePlaces,
        saved = favoriteIds,
        onSaved = ::updateFavorites,
        profileData = profileData,
        db = db,
        onSignOut = { auth.signOut() },
    )
}

private fun placeFromDocument(document: com.google.firebase.firestore.DocumentSnapshot): Place {
    val fallback = places.firstOrNull { it.id == document.id }
    val geoPoint = document.getGeoPoint("location")
    val name = document.getString("name") ?: fallback?.name ?: "Local turístico"
    return Place(
        id = document.id,
        name = name,
        category = document.getString("category")
            ?: document.getString("categoryName")
            ?: fallback?.category
            ?: "Ponto turístico",
        description = document.getString("description") ?: fallback?.description.orEmpty(),
        address = document.getString("address") ?: fallback?.address ?: "Teresina, PI",
        lat = document.getDouble("latitude") ?: geoPoint?.latitude ?: fallback?.lat ?: -5.09,
        lng = document.getDouble("longitude") ?: geoPoint?.longitude ?: fallback?.lng ?: -42.81,
        photo = fallback?.photo.orEmpty(),
        hours = document.getString("openingHours") ?: fallback?.hours ?: "Consulte o local",
        fee = document.getString("entryFee") ?: fallback?.fee ?: "Consulte o local",
        featured = document.getBoolean("isFeatured") ?: fallback?.featured ?: false,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreApp(
    user: FirebaseUser,
    spots: List<Place>,
    saved: Set<String>,
    onSaved: (Set<String>) -> Unit,
    profileData: Map<String, Any?>,
    db: FirebaseFirestore,
    onSignOut: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Place?>(null) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Todos") }
    var mapFocus by remember { mutableStateOf<Place?>(null) }
    var locateRequested by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Canvas, surface = Color.White, onBackground = Ink, onSurface = Ink), typography = Typography().let { base -> base.copy(displayLarge = base.displayLarge.copy(fontFamily = Jakarta), displayMedium = base.displayMedium.copy(fontFamily = Jakarta), displaySmall = base.displaySmall.copy(fontFamily = Jakarta), headlineLarge = base.headlineLarge.copy(fontFamily = Jakarta), headlineMedium = base.headlineMedium.copy(fontFamily = Jakarta), headlineSmall = base.headlineSmall.copy(fontFamily = Jakarta), titleLarge = base.titleLarge.copy(fontFamily = Jakarta), titleMedium = base.titleMedium.copy(fontFamily = Jakarta), titleSmall = base.titleSmall.copy(fontFamily = Jakarta), bodyLarge = base.bodyLarge.copy(fontFamily = Jakarta), bodyMedium = base.bodyMedium.copy(fontFamily = Jakarta), bodySmall = base.bodySmall.copy(fontFamily = Jakarta), labelLarge = base.labelLarge.copy(fontFamily = Jakarta), labelMedium = base.labelMedium.copy(fontFamily = Jakarta), labelSmall = base.labelSmall.copy(fontFamily = Jakarta)) }) {
        Scaffold(
            containerColor = Canvas,
            topBar = {
                if (selected != null) {
                    TopAppBar(
                        title = { Text(selected!!.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        navigationIcon = { IconButton(onClick = { selected = null }) { Icon(Icons.Default.ArrowBack, "Voltar") } },
                    )
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf(Icons.Default.Explore to "Explorar", Icons.Default.Map to "Mapa", Icons.Default.Favorite to "Salvos", Icons.Default.Person to "Perfil")
                        .forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = tab == index,
                                onClick = { selected = null; tab = index },
                                icon = { Icon(item.first, null) },
                                label = { Text(item.second) },
                            )
                        }
                }
            },
        ) { padding ->
            val contentModifier = Modifier.padding(padding).windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.statusBars)
            if (selected != null) {
                val place = selected!!
                Detail(place, place.id in saved, { onSaved(if (place.id in saved) saved - place.id else saved + place.id) }, onShowOnMap = { mapFocus = place; selected = null; tab = 1 }, modifier = contentModifier)
            } else {
                when (tab) {
                    0 -> Explore(spots, user.displayName, query, { query = it }, category, { category = it }, saved, onSaved, { selected = it }, { tab = 1; locateRequested = true }, contentModifier)
                    1 -> MapScreen(spots, { selected = it }, mapFocus, { mapFocus = null }, locateRequested, { locateRequested = false }, contentModifier)
                    2 -> PlaceList(spots.filter { it.id in saved }, saved, onSaved, { selected = it }, contentModifier, empty = "Seus locais salvos aparecem aqui.")
                    else -> Profile(user, spots, saved.size, profileData, db, onSignOut, contentModifier)
                }
            }
        }
    }
}

@Composable private fun Explore(spots:List<Place>,displayName:String?,query:String,onQuery:(String)->Unit,category:String,onCategory:(String)->Unit,saved:Set<String>,onSaved:(Set<String>)->Unit,onOpen:(Place)->Unit,onNearby:()->Unit,modifier:Modifier){
 val filtered=spots.filter{(category=="Todos"||it.category==category)&&(query.isBlank()||it.name.contains(query,true)||it.address.contains(query,true)||it.category.contains(query,true))}
 val featured=spots.filter{it.featured}
 LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(start=20.dp,end=20.dp,top=16.dp,bottom=20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  item{val firstName=displayName?.trim()?.split(Regex("\\s+"))?.firstOrNull()?.takeIf{it.isNotBlank()}?:"viajante";Text("Olá, $firstName!",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.ExtraBold,color=Ink);Text("O que vamos explorar hoje?",color=Muted,style=MaterialTheme.typography.bodyMedium);Spacer(Modifier.height(14.dp));OutlinedTextField(query,onQuery,modifier=Modifier.fillMaxWidth(),placeholder={Text("Busque por nome ou categoria")},leadingIcon={Icon(Icons.Default.Search,null,tint=Muted)},trailingIcon={if(query.isNotEmpty())IconButton(onClick={onQuery("")}){Icon(Icons.Default.Close,"Limpar busca")}},shape=RoundedCornerShape(16.dp),singleLine=true,colors=OutlinedTextFieldDefaults.colors(unfocusedBorderColor=Color(0xFFDED8EC),focusedBorderColor=Purple,unfocusedContainerColor=Color.White,focusedContainerColor=Color.White))}
  item{Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Todos","Ponto turístico","Natureza","Lazer","História","Cultura","Artesanato").forEach{val tint=categoryColor(it);FilterChip(selected=category==it,onClick={onCategory(it)},label={Text(it)},leadingIcon={Icon(if(it=="Todos")Icons.Default.Apps else categoryIcon(it),null,tint=if(category==it)Purple else tint,modifier=Modifier.size(17.dp))},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Color(0xFFEEE5FF),containerColor=Color.White))}}}
  if(query.isBlank()&&category=="Todos"){
   if(spots.isNotEmpty()) item{Card(Modifier.fillMaxWidth().height(126.dp).clickable{onNearby()},shape=RoundedCornerShape(22.dp)){Box(Modifier.fillMaxSize()){PlaceImage(spots.firstOrNull{it.id=="ponte-estaiada"}?:spots.first(),Modifier.fillMaxSize());Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xCC1E1239),Color(0x553B2760)))));Row(Modifier.fillMaxSize().padding(18.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Perto de você",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.ExtraBold,color=Color.White);Text("Veja os lugares no mapa",color=Color.White)};Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0x55FFFFFF)),contentAlignment=Alignment.Center){Icon(Icons.Default.MyLocation,null,tint=Color.White,modifier=Modifier.size(26.dp))}}}}}
   if(featured.isNotEmpty())item{Column{Text("Em destaque",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.ExtraBold);Spacer(Modifier.height(8.dp));Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(12.dp)){featured.forEach{FeaturedCard(it,saved,onSaved,onOpen)}}}}
  }
  item{Text(if(query.isBlank()&&category=="Todos")"Lugares para explorar" else "Resultados",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.ExtraBold)}
  items(filtered,key={it.id}){place->PlaceCard(place,saved,onSaved,onOpen)}
  if(filtered.isEmpty()) item{Text("Nenhum lugar encontrado. Tente outro nome ou categoria.",Modifier.padding(vertical=22.dp),color=Muted)}
 }
}
@Composable private fun FeaturedCard(place:Place,saved:Set<String>,onSaved:(Set<String>)->Unit,onOpen:(Place)->Unit){Card(Modifier.width(196.dp).height(238.dp).clickable{onOpen(place)},shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Color.White)){Column{Box(Modifier.fillMaxWidth().height(112.dp)){PlaceImage(place,Modifier.fillMaxSize());IconButton(onClick={onSaved(if(place.id in saved)saved-place.id else saved+place.id)},modifier=Modifier.align(Alignment.TopEnd).padding(4.dp).size(38.dp).background(Color.White,CircleShape)){Icon(if(place.id in saved)Icons.Default.Favorite else Icons.Default.FavoriteBorder,"Salvar",tint=DarkPurple)}};Column(Modifier.padding(horizontal=12.dp,vertical=9.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){Text(place.category,color=categoryColor(place.category),style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold);Text(place.name,maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleSmall);MiniInfo(Icons.Default.Schedule,place.hours);MiniInfo(Icons.Default.ConfirmationNumber,place.fee)}}}}
@Composable
private fun PlaceList(list: List<Place>, saved: Set<String>, onSaved: (Set<String>) -> Unit, onOpen: (Place) -> Unit, modifier: Modifier, empty: String) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFEEE5FF)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Favorite, null, tint = Purple)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Seus lugares salvos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text("Uma lista para planejar seus próximos passeios", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (list.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth().padding(top = 18.dp), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(62.dp).clip(CircleShape).background(Color(0xFFEEE5FF)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.FavoriteBorder, null, tint = Purple, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(13.dp))
                        Text(empty, color = Ink, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text("Explore lugares e toque no coração para guardar seus favoritos.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        items(list, key = { it.id }) { PlaceCard(it, saved, onSaved, onOpen) }
    }
}@Composable private fun PlaceCard(place:Place,saved:Set<String>,onSaved:(Set<String>)->Unit,onOpen:(Place)->Unit){Card(Modifier.fillMaxWidth().clickable{onOpen(place)},shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(defaultElevation=2.dp)){Row(Modifier.heightIn(min=142.dp).padding(10.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.width(106.dp).height(122.dp).clip(RoundedCornerShape(14.dp))){PlaceImage(place,Modifier.fillMaxSize())};Column(Modifier.weight(1f).padding(start=12.dp,end=4.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(place.category,color=categoryColor(place.category),style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.Bold);Text(place.name,fontWeight=FontWeight.ExtraBold,style=MaterialTheme.typography.titleSmall,maxLines=2,overflow=TextOverflow.Ellipsis);MiniInfo(Icons.Default.LocationOn,place.address);MiniInfo(Icons.Default.Schedule,place.hours);MiniInfo(Icons.Default.ConfirmationNumber,place.fee)};IconButton(onClick={onSaved(if(place.id in saved)saved-place.id else saved+place.id)},modifier=Modifier.align(Alignment.Top)){Icon(if(place.id in saved)Icons.Default.Favorite else Icons.Default.FavoriteBorder,"Salvar",tint=if(place.id in saved)Purple else Muted)}}}}
@Composable private fun MiniInfo(icon:androidx.compose.ui.graphics.vector.ImageVector,text:String){Row(verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=Muted,modifier=Modifier.size(13.dp));Spacer(Modifier.width(4.dp));Text(text,color=Muted,style=MaterialTheme.typography.labelSmall,maxLines=1,overflow=TextOverflow.Ellipsis)}}
private fun categoryColor(category:String)=when(category){"Natureza"->Color(0xFF14693C);"Lazer"->Color(0xFF125F82);"História"->Color(0xFF8C431E);"Cultura"->Color(0xFF972B70);"Artesanato"->Color(0xFF725213);else->Purple}
private fun categoryIcon(category:String)=when(category){"Natureza"->Icons.Default.Park;"Lazer"->Icons.Default.Attractions;"História"->Icons.Default.AccountBalance;"Cultura"->Icons.Default.TheaterComedy;"Artesanato"->Icons.Default.Brush;else->Icons.Default.Place}
@Composable private fun PlaceImage(place:Place,modifier:Modifier){val context= LocalContext.current;val id=remember(place.photo){context.resources.getIdentifier(place.photo,"drawable",context.packageName)}; if(id!=0)Image(painterResource(id),place.name,modifier,contentScale=ContentScale.Crop) else Box(modifier.background(Color(0xFFE8DFFC)),contentAlignment=Alignment.Center){Icon(Icons.Default.Place,null,tint=Purple,modifier=Modifier.size(48.dp))}}
@Composable
private fun Detail(place: Place, saved: Boolean, onSaved: () -> Unit, onShowOnMap: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val mapsConfigured = remember {
        runCatching {
            context.packageManager.getApplicationInfo(context.packageName, android.content.pm.PackageManager.GET_META_DATA)
                .metaData?.getString("com.google.android.geo.API_KEY").orEmpty().isNotBlank()
        }.getOrDefault(false)
    }
    val detailCamera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(place.lat, place.lng), 14.5f)
    }
    fun openDirections() {
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${place.lat},${place.lng}")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(282.dp)) {
                PlaceImage(place, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Color(0x550E0920)))
                Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
                    Text(place.category.uppercase(), color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(place.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(place.description, color = Ink, style = MaterialTheme.typography.bodyLarge)
                Text("Informações", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(vertical = 6.dp)) {
                        InfoRow(Icons.Default.LocationOn, "Endereço", place.address)
                        HorizontalDivider(Modifier.padding(start = 58.dp))
                        InfoRow(Icons.Default.Schedule, "Horário de funcionamento", place.hours)
                        HorizontalDivider(Modifier.padding(start = 58.dp))
                        InfoRow(Icons.Default.ConfirmationNumber, "Custo de entrada", place.fee)
                    }
                }
                Text("Localização", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Card(
                    Modifier.fillMaxWidth().clickable { onShowOnMap() },
                    shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column {
                        if (mapsConfigured) {
                            GoogleMap(
                                modifier = Modifier.fillMaxWidth().height(166.dp),
                                cameraPositionState = detailCamera,
                                uiSettings = MapUiSettings(zoomControlsEnabled = false, scrollGesturesEnabled = false, zoomGesturesEnabled = false, rotationGesturesEnabled = false, tiltGesturesEnabled = false, compassEnabled = false, mapToolbarEnabled = false),
                            ) {
                                Marker(
                                    state = MarkerState(LatLng(place.lat, place.lng)),
                                    icon = remember(place.category) { categoryMarker(context, place.category, false) },
                                    title = place.name,
                                )
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().height(130.dp).background(Color(0xFFEEE9F7)), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Map, null, tint = Purple, modifier = Modifier.size(32.dp))
                                    Text("Configure a chave do Maps para visualizar o mapa", color = Muted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(place.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Toque para ver no mapa do app", color = Muted, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.OpenInFull, "Abrir no mapa do app", tint = Purple)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onSaved, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                        Icon(if (saved) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null)
                        Spacer(Modifier.width(7.dp))
                        Text(if (saved) "Salvo" else "Salvar lugar")
                    }
                    OutlinedButton(onClick = ::openDirections, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Default.Directions, null)
                        Spacer(Modifier.width(5.dp))
                        Text("Como chegar")
                    }
                }
                OutlinedButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${place.name}\n${place.address}\nhttps://www.google.com/maps/dir/?api=1&destination=${place.lat},${place.lng}")
                        }
                        context.startActivity(Intent.createChooser(send, "Compartilhar local"))
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.Share, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Compartilhar lugar")
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = Purple, modifier = Modifier.size(22.dp))
        Column(Modifier.padding(start = 14.dp)) {
            Text(label, color = Muted, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(2.dp))
            Text(value, color = Ink, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
@Composable
private fun MapScreen(
    spots: List<Place>,
    onOpen: (Place) -> Unit,
    focusedPlace: Place?,
    onFocusHandled: () -> Unit,
    locateRequested: Boolean,
    onLocateHandled: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val apiKey = remember {
        try {
            val appInfo = context.packageManager.getApplicationInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_META_DATA,
            )
            appInfo.metaData?.getString("com.google.android.geo.API_KEY").orEmpty()
        } catch (_: Exception) {
            ""
        }
    }
    var picked by remember { mutableStateOf<Place?>(null) }
    var category by remember { mutableStateOf("Todos") }
    var satellite by remember { mutableStateOf(false) }
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-5.09, -42.81), 12f)
    }
    val scope = rememberCoroutineScope()

    fun moveTo(location: LatLng) {
        currentLocation = location
        scope.launch { camera.animate(CameraUpdateFactory.newLatLngZoom(location, 15.5f)) }
    }

    @Suppress("MissingPermission", "DEPRECATION")
    fun readCurrentLocation() {
        try {
            val manager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
            val providers = manager.getProviders(true)
            val provider = providers.firstOrNull { it == LocationManager.NETWORK_PROVIDER }
                ?: providers.firstOrNull { it == LocationManager.GPS_PROVIDER }
                ?: providers.firstOrNull()
            if (provider == null) {
                android.widget.Toast.makeText(context, "Ative a localização do aparelho.", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
            manager.getLastKnownLocation(provider)?.let { moveTo(LatLng(it.latitude, it.longitude)) }
            manager.requestSingleUpdate(provider, object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    moveTo(LatLng(location.latitude, location.longitude))
                    manager.removeUpdates(this)
                }
            }, Looper.getMainLooper())
        } catch (_: SecurityException) {
            android.widget.Toast.makeText(context, "Permita o acesso à localização para centralizar o mapa.", android.widget.Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            android.widget.Toast.makeText(context, "Não foi possível obter sua localização.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result[android.Manifest.permission.ACCESS_FINE_LOCATION] == true || result[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            readCurrentLocation()
        } else {
            android.widget.Toast.makeText(context, "Permita a localização para usar Perto de você.", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun locateMe() {
        val fine = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (fine || coarse) readCurrentLocation()
        else locationPermission.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    LaunchedEffect(focusedPlace?.id) {
        focusedPlace?.let { place ->
            category = place.category
            picked = place
            camera.animate(CameraUpdateFactory.newLatLngZoom(LatLng(place.lat, place.lng), 15.5f))
            onFocusHandled()
        }
    }
    LaunchedEffect(locateRequested) {
        if (locateRequested) {
            if (apiKey.isBlank()) {
                android.widget.Toast.makeText(context, "Configure a chave do Maps para ver sua localização no mapa.", android.widget.Toast.LENGTH_LONG).show()
            } else locateMe()
            onLocateHandled()
        }
    }

    if (apiKey.isBlank()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFEEE5FF)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = Purple, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Mapa pronto para configurar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink)
                    Text("Adicione sua chave em local.properties para ver os pins no Google Maps. Você ainda pode explorar os locais abaixo.", color = Muted)
                    Spacer(Modifier.height(14.dp))
                    spots.forEach { place ->
                        TextButton(onClick = { picked = place }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Place, null, tint = categoryColor(place.category))
                            Text(place.name, Modifier.weight(1f).padding(start = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Default.ChevronRight, null, tint = Muted)
                        }
                    }
                    picked?.let { place ->
                        Button(onClick = { onOpen(place) }, modifier = Modifier.fillMaxWidth()) { Text("Ver detalhes de ${place.name}", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
    } else {
        val visibleSpots = spots.filter { category == "Todos" || it.category == category }
        Box(modifier.fillMaxSize()) {
            GoogleMap(Modifier.fillMaxSize(), cameraPositionState = camera, properties = MapProperties(mapType = if (satellite) MapType.SATELLITE else MapType.NORMAL)) {
                visibleSpots.forEach { place ->
                    Marker(
                        state = MarkerState(LatLng(place.lat, place.lng)),
                        icon = remember(place.category, picked?.id == place.id) {
                            categoryMarker(context, place.category, picked?.id == place.id)
                        },
                        title = place.name,
                        snippet = place.category,
                        onClick = { picked = place; true },
                    )
                }
                currentLocation?.let { location ->
                    Marker(
                        state = MarkerState(location),
                        icon = remember { locationMarker(context) },
                        title = "Você está aqui",
                        snippet = "Sua localização atual",
                    )
                }
            }
            Card(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .96f)), elevation = CardDefaults.cardElevation(4.dp)) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Explore, null, tint = Purple)
                        Column(Modifier.weight(1f).padding(start = 9.dp)) {
                            Text("Explore pelo mapa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text("${visibleSpots.size} lugares em Teresina", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { satellite = !satellite }) { Icon(Icons.Default.Layers, if (satellite) "Mapa normal" else "Ver satélite", tint = Purple) }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Todos", "Natureza", "Lazer", "História", "Cultura", "Artesanato", "Ponto turístico").forEach { item ->
                            FilterChip(selected = category == item, onClick = { category = item; picked = null }, label = { Text(item) }, leadingIcon = { Icon(categoryIcon(item), null, tint = if (category == item) Purple else categoryColor(item), modifier = Modifier.size(16.dp)) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFEEE5FF), containerColor = Color(0xFFF9F7FD)))
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = ::locateMe,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = if (picked == null) 20.dp else 150.dp),
                containerColor = Color.White,
                contentColor = Purple,
            ) {
                Icon(Icons.Default.MyLocation, "Minha localização")
            }
            picked?.let { place ->
                Card(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .clickable { onOpen(place) },
                    shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(62.dp).clip(RoundedCornerShape(14.dp))) { PlaceImage(place, Modifier.fillMaxSize()) }
                        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                            Text(place.name, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(place.category, color = categoryColor(place.category), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            MiniInfo(Icons.Default.Schedule, place.hours)
                        }
                        Icon(Icons.Default.ChevronRight, "Ver detalhes", tint = Purple)
                    }
                }
            }
        }
    }
}
private fun categoryMarker(context: android.content.Context, category: String, selected: Boolean): BitmapDescriptor {
    val resource = when (category) {
        "Natureza" -> R.drawable.pin_natureza
        "Lazer" -> R.drawable.pin_lazer
        "História" -> R.drawable.pin_historia
        "Cultura" -> R.drawable.pin_cultura
        "Artesanato" -> R.drawable.pin_artesanato
        else -> R.drawable.pin_ponto_turistico
    }
    val source = BitmapFactory.decodeResource(context.resources, resource)
        ?: return BitmapDescriptorFactory.defaultMarker()
    val density = context.resources.displayMetrics.density
    val width = ((if (selected) 55 else 38) * density).toInt()
    val height = (source.height * width.toFloat() / source.width).toInt()
    val scaled = Bitmap.createScaledBitmap(source, width, height, true)
    if (scaled !== source) source.recycle()
    return BitmapDescriptorFactory.fromBitmap(scaled)
}

private fun locationMarker(context: android.content.Context): BitmapDescriptor {
    val source = BitmapFactory.decodeResource(context.resources, R.drawable.pin_voce_esta_aqui)
        ?: return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
    val width = (32 * context.resources.displayMetrics.density).toInt()
    val height = (source.height * width.toFloat() / source.width).toInt()
    val scaled = Bitmap.createScaledBitmap(source, width, height, true)
    if (scaled !== source) source.recycle()
    return BitmapDescriptorFactory.fromBitmap(scaled)
}

@Composable
private fun Profile(
    user: FirebaseUser,
    spots: List<Place>,
    saved: Int,
    profileData: Map<String, Any?>,
    db: FirebaseFirestore,
    onSignOut: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val snackbar = androidx.compose.runtime.rememberCoroutineScope()
    var editing by remember(user.uid) { mutableStateOf(false) }
    var name by remember(user.uid) { mutableStateOf(user.displayName.orEmpty()) }
    var bio by remember(user.uid) { mutableStateOf("") }
    var favoriteId by remember(user.uid) { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var photoMenu by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var photoSaving by remember(user.uid) { mutableStateOf(false) }
    val serverPhoto = profileData["photoBytes"] as? ByteArray
    var displayedPhoto by remember(user.uid) { mutableStateOf(serverPhoto) }

    LaunchedEffect(serverPhoto) {
        if (!photoSaving) displayedPhoto = serverPhoto
    }

    LaunchedEffect(profileData["name"]) {
        if (!editing) name = (profileData["name"] as? String).orEmpty().ifBlank { user.displayName.orEmpty() }
    }
    LaunchedEffect(profileData["bio"]) { if (!editing) bio = profileData["bio"] as? String ?: "" }
    LaunchedEffect(profileData["favoriteSpotId"]) { if (!editing) favoriteId = profileData["favoriteSpotId"] as? String }

    fun savePhoto(bytes: ByteArray?) {
        val previousPhoto = displayedPhoto
        displayedPhoto = bytes
        photoSaving = true
        message = "Salvando foto…"
        db.collection("users").document(user.uid)
            .set(mapOf("photo" to (bytes?.let { Blob.fromBytes(it) } ?: FieldValue.delete())), SetOptions.merge())
            .addOnFailureListener { error ->
                photoSaving = false
                displayedPhoto = previousPhoto
                message = "Não foi possível salvar a foto: ${error.localizedMessage ?: "verifique a conexão e as regras do Firestore"}"
            }
            .addOnSuccessListener {
                photoSaving = false
                displayedPhoto = bytes
                message = if (bytes == null) "Foto removida." else "Foto atualizada."
            }
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching { readProfilePhoto(context, uri) }
                .onSuccess(::savePhoto)
                .onFailure { error -> message = "Não foi possível abrir essa imagem: ${error.localizedMessage ?: error.javaClass.simpleName}" }
        }
    }
    var pendingCameraUri by remember(user.uid) { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (captured && uri != null) {
            runCatching { readProfilePhoto(context, uri) }
                .onSuccess(::savePhoto)
                .onFailure { error -> message = "Não foi possível processar essa foto: ${error.localizedMessage ?: error.javaClass.simpleName}" }
                .also { runCatching { context.contentResolver.delete(uri, null, null) } }
        } else if (uri != null) {
            runCatching { context.contentResolver.delete(uri, null, null) }
        }
    }
    val avatar = remember(displayedPhoto) {
        displayedPhoto?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    val favoritePlace = spots.firstOrNull { it.id == (profileData["favoriteSpotId"] as? String) }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(166.dp).clip(RoundedCornerShape(24.dp))) {
            spots.firstOrNull { it.id == "ponte-estaiada" }?.let { PlaceImage(it, Modifier.fillMaxSize()) }
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x220E0920), Color(0xB31E1239)))))
            Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text("Explore Teresina", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("Meu perfil", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(18.dp))
        Box {
            Box(Modifier.size(112.dp).clip(CircleShape).background(Color(0xFFEDE4FF)), contentAlignment = Alignment.Center) {
                if (avatar != null) Image(avatar, "Foto de perfil", Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                else Icon(Icons.Default.Person, null, tint = Purple, modifier = Modifier.size(56.dp))
            }
            IconButton(onClick = { photoMenu = true }, modifier = Modifier.align(Alignment.BottomEnd).size(40.dp).background(Purple, CircleShape)) {
                Icon(Icons.Default.CameraAlt, "Alterar foto", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            DropdownMenu(expanded = photoMenu, onDismissRequest = { photoMenu = false }) {
                DropdownMenuItem(text = { Text("Escolher da galeria") }, leadingIcon = { Icon(Icons.Default.PhotoLibrary, null) }, onClick = { photoMenu = false; gallery.launch("image/*") })
                DropdownMenuItem(text = { Text("Tirar uma foto") }, leadingIcon = { Icon(Icons.Default.CameraAlt, null) }, onClick = {
                    photoMenu = false
                    runCatching {
                        val directory = java.io.File(context.cacheDir, "profile-photos").apply { mkdirs() }
                        val file = java.io.File(directory, "profile-${System.currentTimeMillis()}.jpg").apply { createNewFile() }
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    }.onSuccess { uri ->
                        pendingCameraUri = uri
                        camera.launch(uri)
                    }.onFailure { message = "Não foi possível abrir a câmera." }
                })
                if (displayedPhoto != null) DropdownMenuItem(text = { Text("Remover foto") }, leadingIcon = { Icon(Icons.Default.DeleteOutline, null) }, onClick = { photoMenu = false; savePhoto(null) })
            }
        }
        Spacer(Modifier.height(12.dp))
        Text((profileData["name"] as? String).orEmpty().ifBlank { user.displayName ?: "Explore Teresina" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(user.email.orEmpty(), color = Muted)
        val bioText = profileData["bio"] as? String ?: ""
        if (bioText.isNotBlank()) Text(bioText, Modifier.padding(top = 12.dp), color = Muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProfileStat(saved.toString(), "Lugares salvos", Modifier.weight(1f))
            ProfileStat(spots.size.toString(), "Pontos no mapa", Modifier.weight(1f))
        }
        favoritePlace?.let {
            Card(Modifier.fillMaxWidth().padding(top = 14.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, null, tint = Purple)
                    Column(Modifier.padding(start = 10.dp)) {
                        Text("Meu lugar favorito", color = Muted, style = MaterialTheme.typography.labelMedium)
                        Text(it.name, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        message?.let { Text(it, Modifier.padding(top = 12.dp), color = if (photoSaving) Muted else Purple, style = MaterialTheme.typography.bodySmall) }
        Spacer(Modifier.height(18.dp))
        Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.Edit, null)
            Spacer(Modifier.width(8.dp))
            Text("Editar perfil")
        }
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Sair da conta")
        }
    }

    if (editing) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { if (!saving) editing = false },
            title = { Text("Editar perfil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it.take(60) }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bio, { bio = it.take(160) }, label = { Text("Descrição") }, placeholder = { Text("Conte um pouco sobre você e suas viagens.") }, minLines = 3, maxLines = 4, modifier = Modifier.fillMaxWidth())
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(spots.firstOrNull { it.id == favoriteId }?.name ?: "Escolher lugar favorito", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 280.dp)) {
                            DropdownMenuItem(text = { Text("Nenhum") }, onClick = { favoriteId = null; expanded = false })
                            spots.sortedBy { it.name }.forEach { place ->
                                DropdownMenuItem(text = { Text(place.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }, onClick = { favoriteId = place.id; expanded = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(enabled = !saving && name.isNotBlank(), onClick = {
                    saving = true
                    val updatedName = name.trim()
                    val request = com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(updatedName).build()
                    user.updateProfile(request).addOnCompleteListener { result ->
                        if (result.isSuccessful) {
                            db.collection("users").document(user.uid).set(
                                mapOf("name" to updatedName, "bio" to bio.trim(), "favoriteSpotId" to (favoriteId ?: FieldValue.delete())),
                                SetOptions.merge(),
                            ).addOnCompleteListener { saveResult ->
                                saving = false
                                if (saveResult.isSuccessful) editing = false else message = "Não foi possível salvar o perfil."
                            }
                        } else {
                            saving = false
                            message = "Não foi possível atualizar seu nome."
                        }
                    }
                }) { Text(if (saving) "Salvando…" else "Salvar") }
            },
            dismissButton = { OutlinedButton(enabled = !saving, onClick = { editing = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Purple, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun encodeProfilePhoto(bitmap: Bitmap): ByteArray {
    val ratio = minOf(1f, 512f / maxOf(bitmap.width, bitmap.height))
    val scaled = if (ratio < 1f) Bitmap.createScaledBitmap(bitmap, (bitmap.width * ratio).toInt(), (bitmap.height * ratio).toInt(), true) else bitmap
    var quality = 82
    var bytes: ByteArray
    do {
        val output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
        bytes = output.toByteArray()
        quality -= 8
    } while (bytes.size > 700 * 1024 && quality >= 42)
    return bytes
}

private fun readProfilePhoto(context: android.content.Context, uri: Uri): ByteArray {
    val source = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: error("O Android não conseguiu abrir o arquivo selecionado")
    check(source.isNotEmpty()) { "A imagem selecionada está vazia" }
    val orientation = runCatching {
        ByteArrayInputStream(source).use { input ->
            ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(source, 0, source.size, bounds)
    check(bounds.outWidth > 0 && bounds.outHeight > 0) { "O arquivo selecionado não é uma imagem compatível" }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1024) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap = BitmapFactory.decodeByteArray(source, 0, source.size, options)
        ?: error("Não foi possível decodificar a imagem selecionada")
    val oriented = applyExifOrientation(bitmap, orientation)
    return try {
        encodeProfilePhoto(oriented)
    } finally {
        if (oriented !== bitmap) oriented.recycle()
        bitmap.recycle()
    }
}

private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val transform = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> transform.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { transform.setRotate(90f); transform.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> transform.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { transform.setRotate(270f); transform.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> transform.setRotate(270f)
        else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, transform, true)
}
