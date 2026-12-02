import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.andura.designsystem.loading.shimmer
import com.andura.designsystem.theme.CardBackground
import com.andura.designsystem.theme.DarkText
import com.andura.designsystem.theme.TextPlaceholder

data class SearchMovieUiModel(
    val id: Int,
    val title: String,
    val genre: String,
    val releaseDate: String,
    val posterUrl: String,
    val description: String = ""
)

@Composable
fun SearchMovieItem(
    movie: SearchMovieUiModel,
    onMovieClick: (SearchMovieUiModel) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onMovieClick(movie) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .width(80.dp)
                .height(110.dp)
                .shimmer(20.dp, isLoading)
        ) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Informações do filme (Título, Gênero, Data)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier.shimmer(20.dp, isLoading),
                text = movie.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = movie.genre,
                fontSize = 14.sp,
                color = TextPlaceholder,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                modifier = Modifier.shimmer(20.dp, isLoading),
                text = movie.releaseDate,
                fontSize = 14.sp,
                color = TextPlaceholder,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}