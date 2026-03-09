package com.vivek.movieapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vivek.movieapp.R
import com.vivek.movieapp.data.ImageUrlHelper
import com.vivek.movieapp.data.Movie
import com.vivek.movieapp.ui.components.RatingBadge
import com.vivek.movieapp.ui.theme.GradientBlack85
import com.vivek.movieapp.ui.theme.TextWhite60
import com.vivek.movieapp.ui.theme.TextWhite70
import com.vivek.movieapp.ui.theme.TextWhite80

@Composable
fun HeroBanner(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(ImageUrlHelper.getImageUrl(movie.posterPath, ImageUrlHelper.SIZE_W1280))
                .crossfade(true)
                .build(),
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, GradientBlack85),
                        startY = 100f
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Text(
                text = movie.title ?: stringResource(R.string.unknown),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RatingBadge(rating = movie.voteAverage)
                movie.releaseDate?.take(4)?.let { year ->
                    Text(
                        text = year,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite80
                    )
                }
                movie.originalLanguage?.uppercase()?.let { lang ->
                    Text(
                        text = lang,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite60
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = movie.overview ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = TextWhite70,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
