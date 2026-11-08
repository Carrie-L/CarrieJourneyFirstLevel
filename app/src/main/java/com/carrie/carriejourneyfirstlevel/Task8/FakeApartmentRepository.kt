package com.carrie.carriejourneyfirstlevel.Task8

import com.carrie.carriejourneyfirstlevel.Apartment
import kotlin.collections.associateBy

class FakeApartmentRepository : Repository<Apartment> {

    private val apartments = listOf(
          Apartment(1, "中目黑27㎡", 100000, 5),
          Apartment(2, "板桥47㎡", 80000, 3),
          Apartment(3, "江源37㎡", 70000, 6),
          Apartment(4, "白金台27㎡", 90000, 2),
          Apartment(5, "埼玉37㎡", 50000, 30),
          Apartment(6, "森林公园27㎡", 40000, 20),
          Apartment(7, "森林公园67㎡", 70000, 8),
    )

    private val apartmentsByIdMap = apartments.associateBy { it.id }

    override suspend fun getAll(): List<Apartment>  = apartments

    override suspend fun getById(id: Int): Apartment? = apartmentsByIdMap[id]
}