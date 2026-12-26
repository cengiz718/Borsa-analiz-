package com.borsaakil.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val bg=Color(0xFF08111F)
private val panel=Color(0xFF142238)
private val gold=Color(0xFFE6B85C)
private val muted=Color(0xFF9EADC1)

private data class Asset(val ticker:String,val title:String,val group:String,val drivers:String)
private val metals=listOf(
    Asset("XAU","Altın","Kıymetli maden","Reel faiz • ABD doları • merkez bankası alımları • enflasyon beklentileri"),
    Asset("XAG","Gümüş","Kıymetli maden","Sanayi talebi • güneş paneli • altın/gümüş rasyosu"),
    Asset("XPT","Platin","Kıymetli maden","Otomotiv katalizörleri • arz dengesi • ikame talebi"),
    Asset("XPD","Paladyum","Kıymetli maden","Otomotiv talebi • arz yoğunlaşması • ikame riski")
)
private val commodities=listOf(
    Asset("BRENT","Brent petrol","Enerji","OPEC+ • stoklar • jeopolitik risk • küresel talep"),
    Asset("NG","Doğal gaz","Enerji","Hava durumu • depolama • LNG arzı"),
    Asset("HG","Bakır","Sanayi metalleri","Çin talebi • enerji dönüşümü • maden arzı"),
    Asset("WHEAT","Buğday","Tarım","Rekolte • hava koşulları • ihracat kısıtları"),
    Asset("CORN","Mısır","Tarım","Hasat • yem talebi • biyoyakıt"),
    Asset("COFFEE","Kahve","Tarım","Brezilya/Vietnam üretimi • hava koşulları")
)
private val shares=listOf("THYAO","FROTO","TUPRS","BIMAS","ASELS","AKBNK","SISE","TCELL","ENKAI","PGSUS")

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{BorsaApp()}}
}
@Composable private fun BorsaApp(){
    var page by remember{mutableIntStateOf(0)}
    MaterialTheme(colorScheme=darkColorScheme(primary=gold,background=bg,surface=panel)){
        Scaffold(containerColor=bg,bottomBar={
            NavigationBar(containerColor=panel){
                val labels=listOf("Genel","Hisseler","Metaller","Emtialar","Portföy")
                val icons=listOf(Icons.Default.Dashboard,Icons.Default.Leaderboard,Icons.Default.Diamond,Icons.Default.Public,Icons.Default.AccountBalanceWallet)
                labels.forEachIndexed{i,label->NavigationBarItem(selected=page==i,onClick={page=i},icon={Icon(icons[i],contentDescription=label)},label={Text(label)},colors=NavigationBarItemDefaults.colors(selectedIconColor=gold,selectedTextColor=gold,indicatorColor=Color(0xFF263B56),unselectedTextColor=muted))}
            }
        }){pad->when(page){
            0->Overview(Modifier.padding(pad))
            1->ShareScreen(Modifier.padding(pad))
            2->AssetScreen(Modifier.padding(pad),"KIYMETLİ MADENLER",metals)
            3->AssetScreen(Modifier.padding(pad),"DİĞER EMTİALAR",commodities)
            else->Portfolio(Modifier.padding(pad))
        }}
    }
}
@Composable private fun Screen(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(17.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){item{Column(verticalArrangement=Arrangement.spacedBy(13.dp),content=content)}}
}
@Composable private fun Brand(){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
        Column{Text("BORSA AKIL AI",color=gold,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("Çoklu varlık araştırma terminali",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)}
        Surface(color=Color(0xFF293B52),shape=RoundedCornerShape(50)){Text("BETA",color=gold,fontSize=10.sp,modifier=Modifier.padding(10.dp))}
    }
}
@Composable private fun CardBox(content:@Composable ColumnScope.()->Unit){
    Card(colors=CardDefaults.cardColors(containerColor=panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp),content=content)}
}
@Composable private fun Overview(modifier:Modifier)=Screen(modifier){
    Brand()
    CardBox{
        Text("PİYASA VERİ DURUMU",color=muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
        Text("Veri sağlayıcı bağlantısı bekleniyor",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)
        Text("Canlı fiyat veya yatırım sinyali gösterilmez. Veri kaynağı bağlandığında zaman damgası ve gecikme bilgisi görünür.",color=muted,fontSize=12.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
            listOf("BIST","ALTIN","GÜMÜŞ").forEach{Column(Modifier.weight(1f)){Text(it,color=muted,fontSize=10.sp);Text("—",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Veri yok",color=muted,fontSize=9.sp)}}
        }
    }
    Text("Varlık evreni",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold)
    CardBox{
        Text("10 hisse • 4 kıymetli maden • 6 emtia",color=gold,fontWeight=FontWeight.Bold)
        Text("Hisse senetleri, altın, gümüş, platin, paladyum, petrol, doğal gaz, bakır ve seçili tarım ürünleri tek terminalde izlenir.",color=muted,fontSize=12.sp)
    }
    Text("Model; temel analiz, makroekonomi, teknik trend, değerleme ve risk ölçümlerini ayrı varlık sınıflarına göre uygular.",color=muted,fontSize=12.sp)
}
@Composable private fun ShareScreen(modifier:Modifier)=Screen(modifier){
    Brand();Text("HİSSE SENEDİ İZLEME EVRENİ",color=gold,fontSize=11.sp,fontWeight=FontWeight.Bold)
    Text("Örnek sembol listesi; otomatik puanlama ve al/sat sinyali henüz aktif değildir.",color=muted,fontSize=12.sp)
    shares.forEachIndexed{i,s->CardBox{Row(verticalAlignment=Alignment.CenterVertically){Text("%02d".format(i+1),color=gold,fontWeight=FontWeight.Bold);Text(s,color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(start=12.dp));Spacer(Modifier.weight(1f));Text("Veri bekleniyor",color=muted,fontSize=10.sp)}}}
}
@Composable private fun AssetScreen(modifier:Modifier,title:String,data:List<Asset>)=Screen(modifier){
    Brand();Text(title,color=gold,fontSize=11.sp,fontWeight=FontWeight.Bold)
    Text("Fiyatlar bağlanmadığı için değerler boş bırakılmıştır. Kaynak ve güncelleme saati gelmeden tahmini fiyat üretilmez.",color=muted,fontSize=12.sp)
    data.forEach{a->
        CardBox{
            Row(verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f)){Text(a.title,color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold);Text(a.ticker+" • "+a.group,color=gold,fontSize=11.sp)}
                Column(horizontalAlignment=Alignment.End){Text("—",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Fiyat bekleniyor",color=muted,fontSize=9.sp)}
            }
            HorizontalDivider(color=Color(0xFF34445A))
            Text("Temel fiyat sürücüleri",color=muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
            Text(a.drivers,color=Color.White,fontSize=12.sp)
            Text("Analiz: trend • oynaklık • momentum • makro duyarlılık • risk",color=muted,fontSize=10.sp)
        }
    }
}
@Composable private fun Portfolio(modifier:Modifier)=Screen(modifier){
    Brand();CardBox{
        Text("SANAL PORTFÖY",color=gold,fontSize=11.sp,fontWeight=FontWeight.Bold)
        Text("₺100.000",color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold)
        Text("Örnek bakiye • gerçek hesap bağlantısı yok",color=muted,fontSize=11.sp)
        HorizontalDivider(color=Color(0xFF34445A))
        Text("Hisse / altın / gümüş / emtia dağılımı: henüz işlem kaydı yok",color=muted,fontSize=12.sp)
    }
    Text("Bu uygulama emir iletmez ve gerçek para işlemi yapmaz.",color=muted,fontSize=12.sp)
}
