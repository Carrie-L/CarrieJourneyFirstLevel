package com.carrie.carriejourneyfirstlevel.task7

class SealedPractice {
}

// 一、方案 A：带分页状态的「无限滚动版」
//场景：房产列表页，下拉刷新 + 上拉加载更多。加载更多时，列表不能变成全屏 Loading，而是底部出现一个小的 loading footer。
sealed class UiStateA{
//    data
}