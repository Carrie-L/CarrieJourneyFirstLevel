package com.carrie.carriejourneyfirstlevel.Task8

interface Repository<T> {

   suspend fun getAll():List<T>

   suspend fun  getById(id: Int) : T?
}