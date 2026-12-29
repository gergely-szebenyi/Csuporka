package com.prekogdevs.csuporka.backend.recipes.infra

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface SpringDataRecipeRepository : JpaRepository<RecipeEntity, UUID> {

    /** The name column's collation gives the Hungarian order. */
    @Query(
        """
        SELECT r
        FROM RecipeEntity r
        LEFT JOIN FETCH r.categories
        WHERE r.householdId = :householdId
        ORDER BY r.name, r.createdAt, r.id
        """,
    )
    fun findCollection(householdId: UUID): List<RecipeEntity>

    /** One statement, so a read never mixes the state before and after an update. */
    @Query(
        """
        SELECT r
        FROM RecipeEntity r
        LEFT JOIN FETCH r.ingredients
        LEFT JOIN FETCH r.categories
        WHERE r.id = :id AND r.householdId = :householdId
        """,
    )
    fun findWhole(id: UUID, householdId: UUID): RecipeEntity?

    /**
     * Locks the recipe's row until the transaction ends. It must not fetch the lines and categories:
     * after a wait they would be the ones from before it. They are loaded later, under the lock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RecipeEntity r WHERE r.id = :id AND r.householdId = :householdId")
    fun findLocked(id: UUID, householdId: UUID): RecipeEntity?
}
