package com.example.wearapplication.tile


import android.content.Context

import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout

import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.example.wearapplication.presentation.HealthData


import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

class MainTileService : TileService() {

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest
    ): ListenableFuture<TileBuilders.Tile> {
        return Futures.immediateFuture(tile(requestParams, this))
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> {
        return Futures.immediateFuture(
            ResourceBuilders.Resources.Builder()
                .setVersion("1")
                .build()
        )
    }
}

private fun tile(
    requestParams: RequestBuilders.TileRequest,
    context: Context
): TileBuilders.Tile {

    val timeline = TimelineBuilders.Timeline.Builder()
        .addTimelineEntry(
            TimelineBuilders.TimelineEntry.Builder()
                .setLayout(
                    LayoutElementBuilders.Layout.Builder()
                        .setRoot(tileLayout(requestParams, context))
                        .build()
                )
                .build()
        )
        .build()

    return TileBuilders.Tile.Builder()
        .setResourcesVersion("1")
        .setTileTimeline(timeline)
        .build()
}

private fun tileLayout(
    requestParams: RequestBuilders.TileRequest,
    context: Context
): LayoutElementBuilders.LayoutElement {
    return PrimaryLayout.Builder(requestParams.deviceConfiguration)
        .setResponsiveContentInsetEnabled(true)
        .setContent(
            LayoutElementBuilders.Column.Builder()

                .addContent(
                    Text.Builder(context, "Heart Rate")
                        .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                        .build()
                )

                .addContent(
                    Text.Builder(context, "${HealthData.heartRate} bpm")
                        .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                        .build()
                )

                .addContent(
                    Text.Builder(context, "Steps")
                        .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                        .build()
                )

                .addContent(
                    Text.Builder(context, "${HealthData.steps}")
                        .setTypography(Typography.TYPOGRAPHY_CAPTION1)
                        .build()
                )

                .build()
        )
        .build()
}