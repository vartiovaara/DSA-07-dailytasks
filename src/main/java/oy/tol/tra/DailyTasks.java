package oy.tol.tra;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Timer;
import java.util.TimerTask;

/**
 * A class showing your daily schedule using a timer.
 */
public class DailyTasks {

   private QueueInterface<String> dailyTaskQueue = null;
   private Timer timer = null;
   private static final int TASK_DELAY_IN_SECONDS = 1 * 1000;

   private DailyTasks() {
   }

   /** 
    * Execute from the command line:  <code>java -jar target/07-DailyTasks-1.0-SNAPSHOT-jar-with-dependencies.jar</code>
    * @param args Not used.
    */
   public static void main(String[] args) {
      DailyTasks tasks = new DailyTasks();
      tasks.run();
   }

   private void run() {
      try {
         // 1. create a queue for the daily tasks, which are strings.
         dailyTaskQueue = new QueueImplementation<String>();
         // 2. read the tasks for today, enqueueing them.
         readTasks();
         // 3. create the Java Timer used to schedule the daily tasks.
         timer = new Timer();
         // 4. Schedule the timer at a fixed rate with a new TimerTask,
         //    using the delay constant values of the class.
         timer.scheduleAtFixedRate(new TimerTask() {
            // 4.1 in the timer task run:
            @Override
            public void run() {
               // 4.1.1 check if there are tasks in the queue.
               if (!dailyTaskQueue.isEmpty()) {
                  // 4.1.2 if yes, print the task from the queue, dequeueing it.
                  System.out.println(dailyTaskQueue.dequeue());
                  return;
               }
               // 4.1.3 if not, cancel the timer.
               timer.cancel();
            }
         }, TASK_DELAY_IN_SECONDS, TASK_DELAY_IN_SECONDS);
      } catch (IOException e) {
         System.out.println("Something went wrong :( " + e.getLocalizedMessage());
      }
   }

   private void readTasks() throws IOException {

      String tasks;
      try (InputStream stream = getClass().getClassLoader().getResourceAsStream("DailyTasks.txt")) {
         if (stream == null)
            throw new IOException("DailyTasks.txt was not found in the classpath");

         tasks = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
      }
      String[] allTasks = tasks.split("\\r?\\n");
      for (String task : allTasks) {
         // Enqueue the task to the Queue implementation:
         if (!task.isBlank()) {
            dailyTaskQueue.enqueue(task);
         }
      }
      // print out to the console the number of tasks in the queue:
      System.out.println("Today you have " + dailyTaskQueue.size() + " tasks in your queue.");
   }
}
