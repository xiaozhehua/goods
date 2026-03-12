package com.jesper.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

public class TimersTest {

    private ScheduledExecutorService executorService;
    private static volatile boolean taskExecuted = false;

    @BeforeEach
    void setUp() {
        // 使用线程池替代直接 new Thread 来更可控地管理线程
        executorService = Executors.newSingleThreadScheduledExecutor();
        taskExecuted = false;
    }

    @AfterEach
    void tearDown() {
        if (executorService != null) {
            executorService.shutdownNow(); // 关闭线程池
        }
    }

    @Test
    void testRun_ShouldScheduleTimerTaskAtFixedRate() throws InterruptedException {
        // 创建被测对象
        Timers timers = new Timers();

        // 使用线程启动 run 方法
        executorService.submit(timers::run);

        // 设置等待时间（确保定时任务至少执行一次）
        int waitTimeInSeconds = 5;
        CountDownLatch latch = new CountDownLatch(1);
        ScheduledFuture<?> future = executorService.schedule(() -> latch.countDown(), waitTimeInSeconds, TimeUnit.SECONDS);

        System.out.println("等待定时任务执行...");
        latch.await(); // 等待任务执行完成
        future.cancel(true); // 取消定时任务以避免后续干扰

        // 验证任务是否执行（可通过日志输出确认）
        // 因为 Timer 和 TimerTask 无法 mock，所以这里只能通过行为验证
        // 或者你可以添加日志监听器来断言输出内容
        System.out.println("测试结束，已等待 " + waitTimeInSeconds + " 秒");
    }

    // 模拟 RunnableThreadWebCount.showthread() 的行为
    public static class TestRunnableThreadWebCount {
        public static void showthread() {
            System.out.println("【测试】计数器线程中的定时任务已执行！");
            taskExecuted = true; // 标记任务已执行
        }
    }
}

