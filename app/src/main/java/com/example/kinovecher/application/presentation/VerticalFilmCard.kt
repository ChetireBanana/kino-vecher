package com.example.kinovecher.application.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.example.kinovecher.R
import com.example.kinovecher.personalpage.data.PersonInfoDto


@Composable
fun VerticalFilmCard(
    kinopoiskId: Int,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    haveSeenMarker: Boolean = true,
    title: String,
    genre: String,
    onFilmClick: (Int) -> Unit
) {
    val photoSize = Modifier.size(width = 146.dp, height = 201.dp)
    val roundedCorner = RoundedCornerShape(MaterialTheme.shapes.medium.topStart)

    Column(
        modifier = modifier
            .width(146.dp)
            .clickable { onFilmClick(kinopoiskId) }

    ) {
        Box(
            modifier = photoSize
                .then(
                    if (haveSeenMarker) {
                        Modifier.drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Blue.copy(alpha = 0.5f)
                                    )
                                ),
                                blendMode = BlendMode.SrcOver
                            )
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            if (imageUrl == null) {
                Box(
                    modifier = photoSize
                        .clip(roundedCorner)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.image_placeholder),
                        contentDescription = "Image placeholder",
                        modifier = Modifier.size(50.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                AsyncImage(
                    model = imageUrl,
                    placeholder = painterResource(R.drawable.image_placeholder),
                    contentDescription = "Film poster",
                    modifier = photoSize
                        .clip(roundedCorner),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            overflow = TextOverflow.Ellipsis

        )
        Text(
            text = genre,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewFilmCard(
    @PreviewParameter(PersonInfoDtoProvider::class) personInfo: PersonInfoDto
) {
    VerticalFilmCard(
        kinopoiskId = personInfo.films?.first()?.filmId ?: 0,
        personInfo.films?.first()?.posterUrl,
        modifier = Modifier,
        haveSeenMarker = true,
        title = personInfo.films?.first()?.nameRu.toString(),
        genre = personInfo.films?.first()?.genre.toString(),
        onFilmClick = {},
    )
}
