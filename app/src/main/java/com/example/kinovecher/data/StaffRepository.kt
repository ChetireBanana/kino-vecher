package com.example.kinovecher.data

import com.example.kinovecher.data.models.StaffDto
import javax.inject.Inject

class StaffRepository @Inject constructor(){

    suspend fun getStaff(filmId:Int):List<StaffDto>?{
        val response = RetrofitInstance.kinopoiskApi.getStaff(filmId)
        return if(response.isSuccessful){
            response.body()?: emptyList()
        } else {
            null
        }
    }
}