package io.github.kiwiwhale.kiwiregistry.core

import io.github.kiwiwhale.kiwiregistry.PRODUCT_REGISTRY
import io.github.kiwiwhale.kiwiregistry.Product
import io.github.kiwiwhale.kiwiregistry.USER_REGISTRY
import io.github.kiwiwhale.kiwiregistry.User
import io.github.kiwiwhale.kiwiregistry.core.registryKey
import io.github.kiwiwhale.kiwiregistry.dsl.registryGraph
import io.github.kiwiwhale.kiwiregistry.exception.RegistryBuildException
import io.github.kiwiwhale.kiwiregistry.exception.RegistryNotFoundException
import io.github.kiwiwhale.kiwiregistry.exception.RegistryTypeMismatchException
import kotlin.test.*

class RegistryGraphTest {

    @Test
    fun `Registry를 조회한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        assertEquals(
            User("Admin", 100),
            graph[USER_REGISTRY]["admin"]
        )
    }

    @Test
    fun `존재하지 않는 Registry를 조회하면 예외를 발생시킨다`() {
        assertFailsWith<RegistryNotFoundException> {
            RegistryGraph.EMPTY[USER_REGISTRY]
        }
    }

    @Test
    fun `존재하는 Registry를 find로 조회한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        assertNotNull(graph.find(USER_REGISTRY))
    }

    @Test
    fun `존재하지 않는 Registry의 find 결과는 null이다`() {
        assertNull(RegistryGraph.EMPTY.find(USER_REGISTRY))
    }

    @Test
    fun `Registry 존재 여부를 확인한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {}
        }

        assertTrue(USER_REGISTRY in graph)
        assertTrue(USER_REGISTRY.id in graph)
    }

    @Test
    fun `RegistryGraph의 크기를 조회한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {}
            registry(PRODUCT_REGISTRY) {}
        }

        assertEquals(2, graph.size)
        assertTrue(graph.isNotEmpty)
        assertFalse(graph.isEmpty)
    }

    @Test
    fun `RegistryGraph의 불변성을 유지한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        @Suppress("UNCHECKED_CAST")
        val mutable = graph[USER_REGISTRY].data as MutableMap<String, User>

        assertFailsWith<UnsupportedOperationException> {
            mutable["guest"] = User("Guest", 1)
        }
    }

    @Test
    fun `RegistryGraph의 빈 인스턴스를 제공한다`() {
        assertTrue(RegistryGraph.EMPTY.isEmpty)
        assertTrue(RegistryGraph.EMPTY.isNotEmpty.not())
        assertEquals(0, RegistryGraph.EMPTY.size)
    }

    @Test
    fun `여러 RegistryGraph를 병합한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        val second = registryGraph {
            registry(PRODUCT_REGISTRY) {}
        }

        val merged = RegistryGraph.merge(first, second)

        assertEquals(2, merged.size)
        assertTrue(USER_REGISTRY in merged)
        assertTrue(PRODUCT_REGISTRY in merged)
    }

    @Test
    fun `동일한 Registry의 Entry를 병합한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
                add("guest", User("Guest", 10))
            }
        }

        val second = registryGraph {
            registry(USER_REGISTRY) {
                add("moderator", User("Moderator", 50))
            }
        }

        val merged = RegistryGraph.merge(first, second)
        val registry = merged[USER_REGISTRY]

        assertEquals(3, registry.size)
        assertEquals(
            listOf("admin", "guest", "moderator"),
            registry.keys.toList()
        )
    }

    @Test
    fun `중복 Entry는 나중에 전달된 Graph의 값으로 교체한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        val second = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Updated Admin", 200))
            }
        }

        val merged = RegistryGraph.merge(first, second)

        assertEquals(
            User("Updated Admin", 200),
            merged[USER_REGISTRY]["admin"]
        )
    }

    @Test
    fun `중복 Entry 교체 시 기존 삽입 순서를 유지한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
                add("guest", User("Guest", 10))
            }
        }

        val second = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Updated Admin", 200))
                add("moderator", User("Moderator", 50))
            }
        }

        val registry = RegistryGraph.merge(first, second)[USER_REGISTRY]

        assertEquals(
            listOf("admin", "guest", "moderator"),
            registry.keys.toList()
        )

        assertEquals(
            User("Updated Admin", 200),
            registry["admin"]
        )
    }

    @Test
    fun `병합해도 원본 RegistryGraph는 변경되지 않는다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        val second = registryGraph {
            registry(USER_REGISTRY) {
                add("guest", User("Guest", 10))
            }
        }

        RegistryGraph.merge(first, second)

        assertEquals(1, first[USER_REGISTRY].size)
        assertEquals(1, second[USER_REGISTRY].size)

        assertTrue("guest" !in first[USER_REGISTRY])
        assertTrue("admin" !in second[USER_REGISTRY])
    }

    @Test
    fun `인자가 없는 병합은 EMPTY를 반환한다`() {
        assertSame(
            RegistryGraph.merge(),
            RegistryGraph.EMPTY
        )
    }

    @Test
    fun `병합된 RegistryGraph도 불변성을 유지한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        val merged = RegistryGraph.merge(first)

        @Suppress("UNCHECKED_CAST")
        val mutable = merged[USER_REGISTRY].data as MutableMap<String, User>

        assertFailsWith<UnsupportedOperationException> {
            mutable["guest"] = User("Guest", 10)
        }
    }

    @Test
    fun `getOrThrow로 Registry를 ID로 조회한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        val registry = graph.getOrThrow(USER_REGISTRY.id)

        assertEquals(1, registry.size)
        assertEquals(USER_REGISTRY.id, registry.key.id)
    }

    @Test
    fun `getOrThrow로 Registry를 Typed Key로 조회한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
            }
        }

        assertEquals(
            User("Admin", 100),
            graph.getOrThrow(USER_REGISTRY)["admin"]
        )
    }

    @Test
    fun `존재하지 않는 Registry ID의 getOrThrow는 예외를 발생시킨다`() {
        assertFailsWith<RegistryNotFoundException> {
            RegistryGraph.EMPTY.getOrThrow(USER_REGISTRY.id)
        }
    }

    @Test
    fun `존재하지 않는 Typed Registry의 getOrThrow는 예외를 발생시킨다`() {
        assertFailsWith<RegistryNotFoundException> {
            RegistryGraph.EMPTY.getOrThrow(USER_REGISTRY)
        }
    }

    @Test
    fun `여러 Graph의 Registry 삽입 순서를 유지한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {}
            registry(PRODUCT_REGISTRY) {}
        }

        val second = registryGraph {
            registry(USER_REGISTRY) {}
        }

        val merged = RegistryGraph.merge(first, second)

        assertEquals(
            listOf(USER_REGISTRY.id, PRODUCT_REGISTRY.id),
            merged.registryIds.toList()
        )
    }

    @Test
    fun `Registry ID가 같아도 런타임 타입이 다르면 병합에 실패한다`() {
        val first = registryGraph {
            registry(USER_REGISTRY) {}
        }

        val incompatibleKey =
            registryKey<String, String>(USER_REGISTRY.id)

        val second = registryGraph {
            registry(incompatibleKey) {}
        }

        assertFailsWith<RegistryTypeMismatchException> {
            RegistryGraph.merge(first, second)
        }
    }

    @Test
    fun `edit은 새 그래프를 만들고 원본을 유지한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) {
                add("admin", User("Admin", 100))
                add("guest", User("Guest", 1))
            }
        }

        val edited = graph.edit(USER_REGISTRY) {
            remove("guest")
            add("dev", User("Dev", 50))
        }

        assertEquals(listOf("admin", "guest"), graph[USER_REGISTRY].keys.toList())
        assertEquals(listOf("admin", "dev"), edited[USER_REGISTRY].keys.toList())
    }

    @Test
    fun `edit은 편집하지 않은 Registry를 공유한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) { add("admin", User("Admin", 100)) }
            registry(PRODUCT_REGISTRY) { add("apple", Product("Apple", 1)) }
        }

        val edited = graph.edit(USER_REGISTRY) { add("guest", User("Guest", 1)) }

        assertSame(graph[PRODUCT_REGISTRY], edited[PRODUCT_REGISTRY])
        assertEquals(graph.registryIds.toList(), edited.registryIds.toList())
    }

    @Test
    fun `edit은 없는 Registry를 생성한다`() {
        val edited = RegistryGraph.EMPTY.edit(USER_REGISTRY) {
            add("admin", User("Admin", 100))
        }

        assertEquals(User("Admin", 100), edited[USER_REGISTRY]["admin"])
    }

    @Test
    fun `edit은 중복 Entry를 거부한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) { add("admin", User("Admin", 100)) }
        }

        assertFailsWith<RegistryBuildException> {
            graph.edit(USER_REGISTRY) { add("admin", User("Other", 1)) }
        }
    }

    @Test
    fun `edit은 타입이 다른 Key를 거부한다`() {
        val graph = registryGraph {
            registry(USER_REGISTRY) { add("admin", User("Admin", 100)) }
        }

        assertFailsWith<RegistryTypeMismatchException> {
            graph.edit(registryKey<String, Product>("example", "users")) { }
        }
    }
}
