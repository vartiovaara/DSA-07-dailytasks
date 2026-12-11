package oy.tol.tra;

/**
 * An implementation of the QueueInterface.
 *
 * @param <E> The type of the elements held in the queue.
 */
public class QueueImplementation<E> implements QueueInterface<E> {

   private Object[] itemArray;
   private int head = 0, tail = 0;
   private int count = 0;
   private static final int DEFAULT_QUEUE_SIZE = 10;

   /**
    * Allocates a queue with a default capacity.
    * @throws QueueAllocationException if the internal array cannot be allocated.
    */
   public QueueImplementation() throws QueueAllocationException {
      this(DEFAULT_QUEUE_SIZE);
   }

   /**
    * Allocates a queue with the given capacity.
    * @param capacity The capacity of the queue.
    * @throws QueueAllocationException if the capacity is less than two or the
    *         internal array cannot be allocated.
    */
   public QueueImplementation(int capacity) throws QueueAllocationException {

      if (capacity < 2)
         throw new QueueAllocationException("Queue capacity must be at least two, was " + capacity);
      
      try {
         itemArray = new Object[capacity];
      } catch (OutOfMemoryError e) {
         throw new QueueAllocationException("Cannot allocate room for the queue");
      }
   }


   /**
    * Doubles the capacity of the internal array and copies the queue elements
    * into the new array in head-to-tail order without gaps.
    * @throws QueueAllocationException if the new array cannot be allocated.
    */
   private void realloc() throws QueueAllocationException {

      int newCapacity = itemArray.length * 2;

      try {
         Object[] newArray = new Object[newCapacity];

         for (int i = 0; i < count; i++)
            newArray[i] = itemArray[(head + i) % itemArray.length];
         
         itemArray = newArray;
         head = 0;
         tail = count;
      } catch (OutOfMemoryError e) {
         throw new QueueAllocationException("Cannot reallocate room for the queue");
      }
   }



   @Override
   public int capacity() {
      return itemArray.length;
   }

   @Override
   public void enqueue(E element) throws QueueAllocationException, NullPointerException {

      if (element == null)
         throw new NullPointerException("Element to enqueue must not be null");
      
      if (count >= itemArray.length)
         realloc();
      
      itemArray[tail] = element;
      tail = (tail + 1) % itemArray.length;
      count++;
   }

   @SuppressWarnings("unchecked")
   @Override
   public E dequeue() throws QueueIsEmptyException {

      if (isEmpty())
         throw new QueueIsEmptyException("Cannot dequeue from an empty queue");

      E element = (E) itemArray[head];
      itemArray[head] = null; // setting slot to null for the gc
      head = (head + 1) % itemArray.length;
      count--;
      return element;
   }

   @SuppressWarnings("unchecked")
   @Override
   public E element() throws QueueIsEmptyException {

      if (isEmpty())
         throw new QueueIsEmptyException("Cannot access an element from an empty queue");

      return (E) itemArray[head];
   }

   @Override
   public int size() {
      return count;
   }

   @Override
   public boolean isEmpty() {
      return count == 0;
   }

   @Override
   public void clear() {
      count = 0;
      head = 0;
      tail = 0;
   }

   @Override
   public String toString() {

      StringBuilder strBuilder = new StringBuilder("[");

      for (int i = 0; i < count; i++) {

         strBuilder.append(itemArray[(head + i) % itemArray.length].toString());
         if (i < count - 1)
            strBuilder.append(", ");
      }
      strBuilder.append("]");
      return strBuilder.toString();
   }
}
