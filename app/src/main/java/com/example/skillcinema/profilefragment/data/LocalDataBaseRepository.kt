package com.example.skillcinema.profilefragment.data

import com.example.skillcinema.data.models.FilmDto
import com.example.skillcinema.localdatabase.dao.CommonDao
import com.example.skillcinema.localdatabase.data.FilmLocalItem
import com.example.skillcinema.localdatabase.data.PersonLocalItem
import com.example.skillcinema.localdatabase.entities.CollectionItemEntity
import com.example.skillcinema.localdatabase.entities.LocalCollectionEntity
import com.example.skillcinema.localdatabase.entities.LocalItemEntity
import com.example.skillcinema.localdatabase.entities.NewLocalCollectionEntity
import com.example.skillcinema.personalpage.data.PersonInfoDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocalDataBaseRepository @Inject constructor(
    private val commonDao: CommonDao
) {

    suspend fun getItemFromDbById(itemId: Int): LocalItemEntity {
        return commonDao.getItemById(itemId)
    }

    fun getCollectionFromDbById(collectionId: Int): Flow<LocalCollectionEntity> {
        return commonDao.getCollectionById(collectionId)
    }

    fun getAllCollectionsFromDB(): Flow<List<LocalCollectionEntity>> {
        return commonDao.getAllCollectionsFromDB()
    }

    fun getAllItemsFlowForCollection(collectionId: Int): Flow<List<LocalItemEntity>> {
        val itemsFlow = commonDao.getAllItemsFlowForCollection(collectionId)

        return itemsFlow.map { collectionItems ->
            val localItemEntities = mutableListOf<LocalItemEntity>()
            for (item in collectionItems) {

                val localItem = commonDao.getItemById(item.itemId)

                localItemEntities.add(localItem)
            }
            localItemEntities
        }
    }


    suspend fun clearCollection(collectionId: Int) {
        commonDao.clearCollectionDeleteItemIfNoDuplicatesAndResetSize(collectionId)
    }

    suspend fun deleteCollectionFromDBById(collectionId: Int){
        commonDao.deleteCollectionFromDBById(collectionId)
    }

    suspend fun adItemToDBFromFilm(filmDto: FilmDto){
        commonDao.insertItemToDB(
            LocalItemEntity.fromFilm(
                FilmLocalItem(
                    id = filmDto.kinopoiskId,
                    title = filmDto.nameRu ?: filmDto.nameOriginal ?: "Без названия",
                    rating = filmDto.ratingKinopoisk ?: filmDto.ratingImdb,
                    genre = filmDto.genres[0].genre,
                    posterUrl = filmDto.posterUrl,
                    year = filmDto.year,
                )
            )
        )

    }

    suspend fun adItemToDBFromPerson(personInfoDto: PersonInfoDto){
        commonDao.insertItemToDB(
            LocalItemEntity.fromPerson(
                PersonLocalItem(
                    id = personInfoDto.personId,
                    name = personInfoDto.nameRu ?: personInfoDto.nameEn ?: "Без имени",
                    profession = personInfoDto.profession ?: "Без профессии",
                    posterUrl = personInfoDto.posterUrl ?: "Без фото",
                )
                )
            )
    }

    suspend fun insertItemInLocalCollectionAndResetSize(collectionId: Int, itemId: Int) {
        commonDao.insertItemInLocalCollectionAndResetSize(
           CollectionItemEntity(collectionId, itemId)
        )
    }

    suspend fun checkIfItemIsInCollection(id: Int, collectionId: Int): Boolean {
        return commonDao.checkIfItemIsInCollection(id, collectionId)
    }

    suspend fun checkIfLocalCollectionExistByTitle(title: String): Boolean{
        return commonDao.checkIfLocalCollectionExistByTitle(title)
    }

    suspend fun insertCollectionToDB(collection: NewLocalCollectionEntity) {
        commonDao.insertNewCollectionInDB(collection)
    }

    fun getCollectionsFlowForItemId(itemId: Int): Flow<List<CollectionItemEntity>> {
        return commonDao.getCollectionsFlowForItemId(itemId)
    }

    suspend fun deleteItemFromLocalCollectionAndResetSize(collectionId: Int, itemId: Int) {
        commonDao.deleteItemFromLocalCollectionAndResetSize(collectionId,  itemId)
    }

}
