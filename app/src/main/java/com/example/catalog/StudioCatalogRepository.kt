package com.example.catalog

import com.example.model.WorkspaceTab

object StudioCatalogRepository {

    val departments: List<StudioDepartment> by lazy {
        val allBlueprints = DepartmentsPart1.blueprints +
            DepartmentsPart2.blueprints +
            DepartmentsPart3.blueprints +
            DepartmentsPart4.blueprints
        allBlueprints.map { CatalogBuilder.buildDepartment(it) }
    }

    val allFeatures: List<StudioFeature> by lazy {
        departments.flatMap { it.features }
    }

    val totalDepartments: Int
        get() = departments.size // 100

    val totalFeatures: Int
        get() = allFeatures.size // 10,000

    fun departmentsForWorkspace(workspace: WorkspaceTab): List<StudioDepartment> {
        if (workspace == WorkspaceTab.HEIGHT) {
            return departments.filter { it.id in listOf(35, 36, 37) }.ifEmpty {
                departments.filter { it.workspace == WorkspaceTab.ACTORS }
            }
        }
        return departments.filter { it.workspace == workspace }
    }

    fun searchFeatures(
        query: String,
        workspaceFilter: WorkspaceTab? = null,
        departmentIdFilter: Int? = null,
        tierFilter: EngineTier? = null,
        limit: Int = 120
    ): List<StudioFeature> {
        val trimmed = query.trim().lowercase()
        val deptPool = when {
            departmentIdFilter != null -> departments.filter { it.id == departmentIdFilter }
            workspaceFilter != null -> departmentsForWorkspace(workspaceFilter)
            else -> departments
        }

        val results = ArrayList<StudioFeature>(limit)
        val secondary = ArrayList<StudioFeature>(limit)
        for (dept in deptPool) {
            if (tierFilter != null && dept.engineTier != tierFilter) continue
            val deptMatches = trimmed.isNotEmpty() && dept.name.lowercase().contains(trimmed)
            for (feature in dept.features) {
                val nameMatches = trimmed.isEmpty() || feature.name.lowercase().contains(trimmed)
                val purposeMatches = trimmed.isNotEmpty() && feature.purpose.lowercase().contains(trimmed)
                val idMatches = trimmed.isNotEmpty() && feature.id.lowercase().contains(trimmed)
                if (deptMatches || idMatches) {
                    results.add(feature)
                    if (results.size >= limit) return results
                } else if (nameMatches || purposeMatches) {
                    if (secondary.size < limit) secondary.add(feature)
                }
            }
        }
        for (feat in secondary) {
            if (results.size >= limit) break
            results.add(feat)
        }
        return results
    }

    fun countByTier(): Map<EngineTier, Int> {
        val counts = mutableMapOf(
            EngineTier.LIVE_COMPOSITOR to 0,
            EngineTier.EXTERNAL_ASSET_PACK to 0,
            EngineTier.ADVANCED_HARDWARE_ENGINE to 0
        )
        departments.forEach { dept ->
            counts[dept.engineTier] = (counts[dept.engineTier] ?: 0) + dept.features.size
        }
        return counts
    }
}
