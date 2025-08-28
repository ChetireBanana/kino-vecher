package com.example.kinovecher.personalpage.presentation


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import coil3.compose.AsyncImage
import com.example.kinovecher.R
import com.example.kinovecher.application.presentation.HidableTopAppBar
import com.example.kinovecher.application.presentation.PersonInfoDtoProvider
import com.example.kinovecher.application.presentation.VerticalFilmCard
import com.example.kinovecher.data.models.PersonInfoFilmDto
import com.example.kinovecher.personalpage.data.PersonInfoDto
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@AndroidEntryPoint
class PersonalPageFragment : Fragment() {


    private val args: PersonalPageFragmentArgs by navArgs()
    private val viewModel: PersonalPageViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getPersonInfo(args.staffId)
        }

        return ComposeView(requireContext()).apply {
            setContent {
                val personInfo by viewModel.personInfoFlow.collectAsStateWithLifecycle()
                PersonalPageScreen(
                    personInfo = personInfo,
                    onBackClick = { findNavController().navigateUp() },
                    onFilmClick = { kinopoiskId ->
                        val action =
                            PersonalPageFragmentDirections.actionPersonalPageFragmentToFilmPageFragment(
                                kinopoiskId
                            )
                        findNavController().navigate(action)
                    },
                    onFilmographyClick = {
                        val action =
                            PersonalPageFragmentDirections.actionPersonalPageFragmentToFilmographyListPageFragment(
                                personInfo?.personId ?: 0
                            )
                        findNavController().navigate(action)
                    }

                )
            }

        }
    }


    @Composable
    fun PersonalPageScreen(
        personInfo: PersonInfoDto?,
        modifier: Modifier = Modifier,
        onBackClick: () -> Unit,
        onFilmClick: (Int) -> Unit,
        onFilmographyClick: () -> Unit
    ) {
        Scaffold(
            topBar = {
                HidableTopAppBar(
                    title = null,
                    onBackClick = onBackClick,
                    isVisible = true,
                    hidable = false
                )
            },
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
        ) { innerPadding ->
            Column(
                modifier = modifier
                    .padding(innerPadding)
                    .padding(start = dimensionResource(R.dimen.start_end_margin)),
                horizontalAlignment = Alignment.Start
            ) {
                ArtistCard(
                    imageUrl = personInfo?.posterUrl,
                    name = personInfo?.nameRu ?: personInfo?.nameEn ?: getString(R.string.no_name),
                    profession = personInfo?.profession ?: "",
                    modifier = modifier,
                )

                FilmCollectionLazyRow(
                    films = personInfo?.films,
                    modifier = modifier
                        .padding(top = dimensionResource(R.dimen.biggest_gap)),
                    onFilmClick = onFilmClick
                )

                FilmographyCard(
                    filmsQuantity = personInfo?.films?.size ?: 0,
                    modifier = modifier
                        .padding(top = dimensionResource(R.dimen.biggest_gap)),
                    onClick = onFilmographyClick
                )
            }
        }
    }


    @Composable
    fun ArtistCard(
        imageUrl: String?,
        name: String,
        profession: String,
        modifier: Modifier
    ) {
        val photoSize = modifier.size(width = 146.dp, height = 201.dp)
        val roundedCorner = RoundedCornerShape(MaterialTheme.shapes.medium.topStart)

        Row(
            verticalAlignment = Alignment.Top,
            modifier = modifier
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
                    contentDescription = "Test",
                    contentScale = ContentScale.Crop,
                    modifier =
                        photoSize.clip(roundedCorner)
                )
            }

            Column(
                horizontalAlignment = Alignment.Start,
                modifier = modifier.padding(start = dimensionResource(R.dimen.small_gap)),
                verticalArrangement = Arrangement.Top,
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = profession,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = modifier.padding(
                        top = dimensionResource(
                            R.dimen.smallest_gap
                        )
                    )
                )
            }
        }
    }

    @Composable
    fun FilmCollectionLazyRow(
        films: List<PersonInfoFilmDto>?,
        modifier: Modifier,
        onFilmClick: (Int) -> Unit
    ) {

        Column(
            modifier = modifier
        ) {
            Text(
                text = getString(R.string.staff_personal_page_title),
                style = MaterialTheme.typography.headlineMedium,
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.smallest_gap))
            ) {
                items(films ?: emptyList()) { film ->
                    VerticalFilmCard(
                        kinopoiskId = film.filmId,
                        imageUrl = film.posterUrl,
                        modifier = Modifier,
                        haveSeenMarker = false,
                        title = film.nameRu ?: film.nameEn ?: "No Name",
                        genre = film.genre ?: film.description ?: "",
                        onFilmClick = onFilmClick,
                    )
                }
            }
        }
    }

    @Composable
    fun FilmographyCard(
        filmsQuantity: Int,
        modifier: Modifier,
        onClick: () -> Unit,
    ) {

        val context = requireContext()
        val filmQuantityText = context.resources.getQuantityString(
            R.plurals.filmography_description,
            filmsQuantity,
            filmsQuantity
        )

        Column(
            modifier = modifier
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = getString(R.string.filmography_title_personal_page),
                    style = MaterialTheme.typography.headlineMedium,
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = onClick
                ) {
                    Text(
                        text = getString(R.string.show_filmography_personal_staff_page),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Text(
                text = filmQuantityText,
            )
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun PreviewPersonalPageScreenMock(
        @PreviewParameter(PersonInfoDtoProvider::class) personInfo: PersonInfoDto
    ) {
        MaterialTheme {
            PersonalPageScreen(
                personInfo = personInfo,
                onBackClick = {},
                onFilmClick = {},
                modifier = Modifier,
                onFilmographyClick = {}
            )
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun PreviewArtistCard(
        @PreviewParameter(PersonInfoDtoProvider::class) personInfo: PersonInfoDto
    ) {
        ArtistCard(
            imageUrl = personInfo.posterUrl,
            name = personInfo.nameRu ?: personInfo.nameEn ?: "No Name",
            profession = personInfo.profession ?: "",
            modifier = Modifier
        )
    }

    @Preview(showBackground = true)
    @Composable
    fun PreviewFilmCollectionLazyRow(

    ) {
        val mockFilms = List(20) {
            PersonInfoFilmDto(
                filmId = it,
                nameRu = "Фильм $it",
                rating = "$it.0",
                posterUrl = null,
                year = 2000 + it,
                nameEn = "Film $it",
                description = "description it",
                professionKey = "Акртёр $it",
                posterUrlPreview = null,
                genre = "Драмма",
            )
        }

        FilmCollectionLazyRow(
            films = mockFilms,
            modifier = Modifier,
            onFilmClick = {}
        )
    }

    @Preview(showBackground = true)
    @Composable
    fun PreviewFilmographyCard(
    ) {
        FilmographyCard(
            filmsQuantity = 10,
            modifier = Modifier,
            onClick = {}
        )
    }
}


