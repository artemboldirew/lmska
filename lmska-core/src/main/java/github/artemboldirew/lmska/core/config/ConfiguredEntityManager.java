package github.artemboldirew.lmska.core.config;

import com.github.artemboldirew.lmska.bibernate.EntityManager;
import com.github.artemboldirew.lmska.bibernate.EntityManagerFactory;
import com.github.artemboldirew.lmska.bring.Environment;
import com.github.artemboldirew.lmska.bring.annotation.Component;
import github.artemboldirew.lmska.core.entity.Category;
import github.artemboldirew.lmska.core.entity.Task;
import github.artemboldirew.lmska.core.entity.TaskAttempt;
import github.artemboldirew.lmska.core.entity.User;


import java.util.UUID;
import java.util.function.Function;

/**
 * Создаёт EntityManager с настройками из Bring
 */
@Component
public final class ConfiguredEntityManager implements AutoCloseable {
    private final EntityManagerFactory factory;
    private final ThreadLocal<EntityManager> currentManager = new ThreadLocal<>();

    /**
     * Открывает базу и заранее создаёт таблицы B2 через поиск сущностей
     */
    public ConfiguredEntityManager(Environment environment) {
        String url = environment.getProperty("bibernate.db.url");
        if (url == null || url.isBlank()) throw new IllegalArgumentException("Missing bibernate.db.url");
        factory = EntityManagerFactory.create(url, environment.getProperty("bibernate.db.username"), environment.getProperty("bibernate.db.password"));
        try (EntityManager manager = factory.createEntityManager()) {
            manager.find(User.class, UUID.randomUUID());
            manager.find(Category.class, UUID.randomUUID());
            manager.find(Task.class, UUID.randomUUID());
            manager.find(TaskAttempt.class, UUID.randomUUID());
        } catch (RuntimeException | Error e) {
            try {
                factory.close();
            } catch (RuntimeException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    public synchronized <T> T inOperation(Function<EntityManager, T> operation) {
        EntityManager manager = currentManager.get();
        if (manager != null) {
            return operation.apply(manager);
        }

        try (EntityManager scopedManager = factory.createEntityManager()) {
            currentManager.set(scopedManager);
            return operation.apply(scopedManager);
        } finally {
            currentManager.remove();
        }
    }

    @Override
    public synchronized void close() {
        factory.close();
    }
}
