package org.example.hazelcast;

import com.hazelcast.config.Config;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.spring.cache.HazelcastCacheManager;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@ComponentScan(basePackages = "org.example.hazelcast")
@Configuration
@EnableCaching
public class HazelcastMain {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext("org.example.hazelcast");
        HazelcastInstance hazelcastInstance = context.getBean(HazelcastInstance.class);
        CacheService cacheService = context.getBean(CacheService.class);

        hazelcastMapTest(hazelcastInstance);
        hazelcastCacheTest(cacheService);

        hazelcastInstance.shutdown();
    }

    public static void hazelcastMapTest(HazelcastInstance hazelcastInstance) {
        IMap<String, Student> students = hazelcastInstance.getMap("students");
        students.put("1", new Student("1", "John", Student.Gender.MALE, 10));
        System.out.println(students.get("1"));
    }

    public static void hazelcastCacheTest(CacheService cacheService) {
        System.out.println("FirstRun");
        System.out.println(cacheService.calculate("1"));
        System.out.println("SecondRun");
        System.out.println(cacheService.calculate("1"));

        cacheService.evict("1");
        System.out.println("ThirdRun");
        System.out.println(cacheService.calculate("1"));
    }

    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();
        config.setClusterName("seminar");
        config.getMapConfig("cache_test").setTimeToLiveSeconds(600);
        return Hazelcast.newHazelcastInstance(config);
    }

    @Bean
    public CacheManager cacheManager(HazelcastInstance hazelcastInstance) {
        return new HazelcastCacheManager(hazelcastInstance);
    }
}
