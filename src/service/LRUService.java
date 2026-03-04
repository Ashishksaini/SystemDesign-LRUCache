package service;

import exceptions.KeyNotFoundException;

import java.util.HashMap;
import java.util.concurrent.locks.ReentrantLock;

public class LRUService <K,V> {
    private Node<K,V> head;
    private Node<K,V> tail;
    private int capacity;

    private HashMap<K,Node<K,V>> map;

    private ReentrantLock lockObj;;

    public LRUService(int capacity){
        if (capacity <= 0) throw new IllegalArgumentException("Invalid value provided, capacity cannot be less equal than 0");
        this.capacity = capacity;
        head  = tail = null;
        lockObj = new ReentrantLock();
        map = new HashMap<>();
    }
    private static class Node<K,V>{
        public Node<K,V> prev;
        public Node<K,V>next;
        public K key;
        public V value;
        public Node(Node<K,V> prev, Node<K,V> next, K key, V value){
            this.prev = prev;
            this.next = next;
            this.key = key;
            this.value = value;
        }
        public Node(K key, V value){
            prev = null;
            next = null;
            this.value = value;
            this.key = key;
        }
    }

    // java function may not execute ina separate thread they may get executed ina single thread
    public void put(K key, V value){
//        if(lockObj.isLocked()) // still will block the thread - do nothing
        lockObj.lock();
        if (map.containsKey(key)){
            Node<K,V> node = map.get(key);
            if(node == head) {
                lockObj.unlock();
                return;
            }
            Node<K,V> lNode = node.prev;
            Node<K,V> rNode  = node.next;
            lNode.next = rNode;
            if(rNode != null) rNode.prev = lNode;
            else tail = lNode;

            node.next = head;
            node.prev = null;
            head.prev = node;
            head = node;
        } else  {
            Node<K,V> node  = new Node<>(key,value);
            if(map.size() < capacity ){
                node.next = head;
                if(head !=null) head.prev = node;
                else { tail  = node;}
                head = node;
                map.put(key, node);
            } else {
                Node<K,V> pTail = tail.prev;
                if (pTail != null){
                    pTail.next = null;
                }
                node.next  =  head;
                head.prev = node;
                head = node;
                map.put(key, node);
            }
        }
        lockObj.unlock();
    }

    public V get(K key){
        lockObj.lock();

        if(map.containsKey(key)){
            V val = (V) map.get(key).value;
            Node<K,V> node = map.get(key);
            if(node == head) {
                lockObj.unlock();
                return val;
            }
            Node<K,V> lNode = node.prev;
            Node<K,V> rNode  = node.next;
            lNode.next = rNode;
            if(rNode != null) rNode.prev = lNode;
            else tail = lNode;

            node.next = head;
            node.prev = null;
            head.prev = node;
            head = node;
            return val;
        } else {
            lockObj.unlock();
            throw new KeyNotFoundException("No entry found for this key provided.");
        }
    }

}
