package br.edu.ifpi.exploreteresina

import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

private val Purple = Color(0xFF6A2BD9)
private val Canvas = Color(0xFFF7F5FE)
private val Ink = Color(0xFF1E1B2E)
private data class Place(val id:String,val name:String,val category:String,val description:String,val address:String,val lat:Double,val lng:Double,val photo:String,val hours:String="Consulte o local",val fee:String="Gratuito",val featured:Boolean=false)
private val places = listOf(
 Place("ponte-estaiada","Ponte Estaiada","Ponto turístico","Cartão-postal de Teresina sobre o rio Poti, com mirante no alto do mastro.","Av. Padre Humberto Pietrogrande, Teresina - PI",-5.0696708,-42.8018048,"ponte_estaiada",featured=true),
 Place("encontro-dos-rios","Parque Ambiental Encontro dos Rios","Natureza","Área de visitação no encontro dos rios Poti e Parnaíba.","Bairro Poti Velho, Teresina - PI",-5.0352634,-42.8391849,"encontro_dos_rios",featured=true),
 Place("parque-lagoas-do-norte","Parque Lagoas do Norte","Natureza","Parque urbano com lagoas, áreas de lazer e espaços esportivos.","Av. Boa Esperança, Teresina - PI",-5.0643412,-42.8345685,"parque_lagoas_do_norte"),
 Place("zoobotanico-teresina","Zoobotânico de Teresina","Natureza","Bioparque com fauna, trilhas e áreas de lazer e esporte.","Av. Presidente Kennedy, s/n, Teresina - PI",-5.0381208,-42.7768648,"zoobotanico_teresina"),
 Place("parque-potycabana","Potycabana Park","Lazer","Parque urbano para atividades ao ar livre e convivência.","Av. Raul Lopes, s/n, Teresina - PI",-5.0855475,-42.7913849,"parque_potycabana",featured=true),
 Place("mercado-mafua","Mercado Público Augusto Ferro (Mercado do Mafuá)","Lazer","Um dos mercados mais antigos de Teresina, com comidas típicas.","Rua Gabriel Ferreira, Teresina - PI",-5.0798505,-42.8158632,"mercado_mafua"),
 Place("palacio-de-karnak","Palácio de Karnak","História","Sede do governo estadual, com salões históricos em mármore.","Av. Antonino Freire, 1450, Teresina - PI",-5.0911378,-42.8115877,"palacio_de_karnak",featured=true),
 Place("museu-do-piaui","Museu do Piauí","História","Museu dedicado à preservação da história e da cultura piauiense.","Rua Areolino de Abreu, Teresina - PI",-5.0898544,-42.8175118,"museu_do_piaui",fee="R$ 5,00",featured=true),
 Place("estacao-ferroviaria-teresina","Estação Ferroviária de Teresina","História","Antiga Estação Frei Serafim, tombada e restaurada.","Av. Miguel Rosa, Teresina - PI",-5.0846118,-42.8039049,"estacao_ferroviaria_teresina"),
 Place("theatro-quatro-de-setembro","Theatro 4 de Setembro","Cultura","Espaço tradicional de apresentações artísticas em Teresina.","Praça Pedro II, Centro, Teresina - PI",-5.0912447,-42.8133934,"theatro_quatro_de_setembro",featured=true),
 Place("teatro-do-boi","Teatro do Boi","Cultura","Teatro com programação de música e peças no antigo matadouro.","Rua Rui Barbosa, Teresina - PI",-5.0682760,-42.8279239,"teatro_do_boi"),
 Place("central-artesanato","Central de Artesanato Mestre Dezinho","Artesanato","Espaço de valorização do artesanato e da produção local.","Praça Pedro II, Centro, Teresina - PI",-5.0923067,-42.8126585,"central_artesanato"), Place("matriz-fatima-santos-francisco-jacinta","Matriz Nossa Senhora de Fátima e Santos Francisco e Jacinta","Ponto turístico","Igreja matriz da paróquia de Fátima, na Praça Dom Avelar.","Praça Dom Avelar, Fátima, Teresina - PI",-5.0032020,-42.8325056,"matriz_fatima_santos_francisco_jacinta"),
 Place("paroquia-santa-edwiges","Paróquia de Santa Edwiges","Ponto turístico","Paróquia da zona Sul vinculada à Arquidiocese de Teresina.","Zona Sul, Teresina - PI",-5.1507690,-42.7562620,"paroquia_santa_edwiges"),
 Place("mercado-renascenca","Mercado Público (Renascença)","Lazer","Mercado da zona Sudeste com frutas, verduras e carnes.","Rua Dr. Pedro Teixeira, Renascença II, Teresina - PI",-5.0992992,-42.7416013,"mercado_renascenca"),
 Place("mercado-parque-piaui","Mercado Público do Parque Piauí","Lazer","Centro de abastecimento da zona Sul, com restaurantes e feira.","Quadra 35, Parque Piauí, Teresina - PI",-5.1429396,-42.7890310,"mercado_parque_piaui"),
 Place("museu-dom-avelar","Museu Dom Avelar Brandão Vilela","História","Acervo de numismática, paleontologia, arqueologia e arte.","Rua Poeta Domingos Fonseca, Cristo Rei, Teresina - PI",-5.1011857,-42.7916183,"museu_dom_avelar",fee="R$ 4,00"),
 Place("centro-cultural-efata","Centro Cultural Efatá (Auditório)","Cultura","Centro cultural com auditório para eventos.","Rua Barras, Memorare, Teresina - PI",-5.0446021,-42.8168742,"centro_cultural_efata"),
 Place("teatro-joao-paulo-ii","Teatro João Paulo II","Cultura","Teatro-escola municipal com oficinas e espetáculos.","Av. Joaquim Nélson, Redonda, Teresina - PI",-5.0961779,-42.7526025,"teatro_joao_paulo_ii"),
 Place("cooperart-poty","Cooperart Poty (com mini museu)","Artesanato","Cooperativa de ceramistas com loja e memorial da cerâmica.","Rua Desembargador Flávio Furtado, Poti Velho, Teresina - PI",-5.0366871,-42.8323137,"cooperart_poty"),
 Place("casa-do-cantador","Casa do Cantador","Artesanato","Espaço dedicado a violeiros, repentistas e poetas populares.","Rua Lúcia, Vermelha, Teresina - PI",-5.1057755,-42.8130971,"casa_do_cantador")
)

class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); val prefs=getSharedPreferences("explore",MODE_PRIVATE); setContent { ExploreApp(prefs.getStringSet("favorites", emptySet())?.toSet()?:emptySet(), { next -> prefs.edit().putStringSet("favorites",next).apply() }) } } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ExploreApp(saved:Set<String>,onSaved:(Set<String>)->Unit){
 var tab by remember { mutableIntStateOf(0) }; var selected by remember { mutableStateOf<Place?>(null) }; var query by remember { mutableStateOf("") }; var category by remember { mutableStateOf("Todos") }
 val categories=listOf("Todos","Natureza","História","Cultura","Lazer","Artesanato","Ponto turístico")
 MaterialTheme(colorScheme=lightColorScheme(primary=Purple,background=Canvas,surface=Color.White,onBackground=Ink,onSurface=Ink)) {
  Scaffold(containerColor=Canvas, topBar={ if(selected==null) TopAppBar(title={Column{Text("Explore Teresina",fontWeight=FontWeight.Bold);Text("Guia turístico · Piauí",style=MaterialTheme.typography.labelMedium,color=Color.Gray)}}, colors=TopAppBarDefaults.topAppBarColors(containerColor=Canvas)) else TopAppBar(title={Text(selected!!.name,maxLines=1,overflow=TextOverflow.Ellipsis)},navigationIcon={IconButton(onClick={selected=null}){Icon(Icons.Default.ArrowBack,"Voltar")}}) }, bottomBar={NavigationBar(containerColor=Color.White){ listOf(Icons.Default.Explore to "Explorar",Icons.Default.Map to "Mapa",Icons.Default.Favorite to "Salvos",Icons.Default.Person to "Perfil").forEachIndexed{ i,pair->NavigationBarItem(selected=tab==i,onClick={selected=null;tab=i},icon={Icon(pair.first,null)},label={Text(pair.second)})} } }){ padding->
   if(selected!=null) Detail(selected!!,saved.contains(selected!!.id),{onSaved(if(selected!!.id in saved)saved-selected!!.id else saved+selected!!.id)},Modifier.padding(padding))
   else when(tab){0->Explore(query,{query=it},category,{category=it},saved,{onSaved(it)}, {selected=it},Modifier.padding(padding));1->MapScreen(saved,{onSaved(it)},{selected=it},Modifier.padding(padding));2->PlaceList(places.filter{it.id in saved},saved,{onSaved(it)},{selected=it},Modifier.padding(padding),empty="Seus locais salvos aparecem aqui.");else->Profile(saved.size,Modifier.padding(padding))}
  }
 }
}

@Composable private fun Explore(query:String,onQuery:(String)->Unit,category:String,onCategory:(String)->Unit,saved:Set<String>,onSaved:(Set<String>)->Unit,onOpen:(Place)->Unit,modifier:Modifier){
 val filtered=places.filter{(category=="Todos"||it.category==category)&&(query.isBlank()||it.name.contains(query,true)||it.address.contains(query,true))}
 LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  item{Text("Oi, viajante! 👋",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold);Text("Encontre seu próximo passeio",color=Color.Gray)}
  item{OutlinedTextField(query,onQuery,modifier=Modifier.fillMaxWidth(),placeholder={Text("Buscar lugares")},leadingIcon={Icon(Icons.Default.Search,null)},shape=RoundedCornerShape(18.dp),singleLine=true)}
  item{Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Todos","Natureza","História","Cultura","Lazer","Artesanato","Ponto turístico").forEach{AssistChip(onClick={onCategory(it)},label={Text(it)},colors=AssistChipDefaults.assistChipColors(containerColor=if(category==it)Color(0xFFEDE4FF) else Color.White))}}}
  item{Text("Explore os locais",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)}
  items(filtered){place->PlaceCard(place,saved,onSaved,onOpen)}
  if(filtered.isEmpty()) item{Text("Nenhum local encontrado.",Modifier.padding(20.dp),color=Color.Gray)}
 }
}
@Composable private fun PlaceList(list:List<Place>,saved:Set<String>,onSaved:(Set<String>)->Unit,onOpen:(Place)->Unit,modifier:Modifier,empty:String){LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){if(list.isEmpty())item{Text(empty,color=Color.Gray)};items(list){PlaceCard(it,saved,onSaved,onOpen)}}}
@Composable private fun PlaceCard(place:Place,saved:Set<String>,onSaved:(Set<String>)->Unit,onOpen:(Place)->Unit){Card(Modifier.fillMaxWidth().clickable{onOpen(place)},shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color.White)){Column{PlaceImage(place,Modifier.fillMaxWidth().height(170.dp));Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(place.category.uppercase(),color=Purple,style=MaterialTheme.typography.labelSmall,fontWeight=FontWeight.Bold);Text(place.name,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium);Text(place.address,maxLines=1,overflow=TextOverflow.Ellipsis,color=Color.Gray)};IconButton(onClick={onSaved(if(place.id in saved)saved-place.id else saved+place.id)}){Icon(if(place.id in saved)Icons.Default.Favorite else Icons.Default.FavoriteBorder,"Salvar",tint=Purple)}}}}}
@Composable private fun PlaceImage(place:Place,modifier:Modifier){val context= LocalContext.current;val id=remember(place.photo){context.resources.getIdentifier(place.photo,"drawable",context.packageName)}; if(id!=0)Image(painterResource(id),place.name,modifier,contentScale=ContentScale.Crop) else Box(modifier.background(Color(0xFFE8DFFC)),contentAlignment=Alignment.Center){Icon(Icons.Default.Place,null,tint=Purple,modifier=Modifier.size(48.dp))}}
@Composable private fun Detail(place:Place,saved:Boolean,onSaved:()->Unit,modifier:Modifier){val context=LocalContext.current;LazyColumn(modifier.fillMaxSize()){item{PlaceImage(place,Modifier.fillMaxWidth().height(270.dp))};item{Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text(place.category.uppercase(),color=Purple,fontWeight=FontWeight.Bold);Text(place.name,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold);Text(place.description);HorizontalDivider();Text("Endereço",fontWeight=FontWeight.Bold);Text(place.address);Text("Funcionamento",fontWeight=FontWeight.Bold);Text(place.hours);Text("Entrada",fontWeight=FontWeight.Bold);Text(place.fee);Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Button(onClick=onSaved){Icon(if(saved)Icons.Default.Favorite else Icons.Default.FavoriteBorder,null);Spacer(Modifier.width(8.dp));Text(if(saved)"Salvo" else "Salvar")};OutlinedButton(onClick={val uri=Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${place.lat},${place.lng}");context.startActivity(Intent(Intent.ACTION_VIEW,uri))}){Icon(Icons.Default.Directions,null);Text(" Como chegar")}}}}}}
@Composable
private fun MapScreen(
    saved: Set<String>,
    onSaved: (Set<String>) -> Unit,
    onOpen: (Place) -> Unit,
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

    if (apiKey.isBlank()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Default.Map, contentDescription = null, tint = Purple, modifier = Modifier.size(56.dp))
            Text("Mapa pronto para configurar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Adicione sua chave do Maps em local.properties. Enquanto isso, os locais abaixo continuam disponíveis.",
                color = Color.Gray,
            )
            Spacer(Modifier.height(12.dp))
            places.forEach { place ->
                TextButton(onClick = { picked = place }) { Text("• ${place.name}") }
            }
            picked?.let { place ->
                Button(onClick = { onOpen(place) }) { Text("Ver detalhes") }
            }
        }
    } else {
        val camera = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(LatLng(-5.09, -42.81), 12f)
        }
        Box(modifier.fillMaxSize()) {
            GoogleMap(Modifier.fillMaxSize(), cameraPositionState = camera) {
                places.forEach { place ->
                    Marker(
                        state = MarkerState(LatLng(place.lat, place.lng)),
                        title = place.name,
                        snippet = place.category,
                        onClick = { picked = place; true },
                    )
                }
            }
            picked?.let { place ->
                Card(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .clickable { onOpen(place) },
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(place.name, fontWeight = FontWeight.Bold)
                        Text(place.address, color = Color.Gray)
                    }
                }
            }
        }
    }
}
@Composable
private fun Profile(saved: Int, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(82.dp).clip(CircleShape).background(Color(0xFFEDE4FF)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Purple, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("Explore Teresina", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Guia turístico de Teresina, Piauí", color = Color.Gray)
        Spacer(Modifier.height(24.dp))
        Text("$saved locais salvos", fontWeight = FontWeight.SemiBold)
        Text("Seus favoritos ficam armazenados neste aparelho.", color = Color.Gray)
    }
}
