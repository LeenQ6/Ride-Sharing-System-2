public class BST<K extends Comparable <K>, T> implements IBST<K, T>{

private BSTNode<K, T > current, root;
private int size; 

public BST(){
current = root = null;
size = 0;
}

public boolean empty(){
return root == null;
}

public int size(){
return size;
}

public boolean findKey(K key){
BSTNode<K, T > t = root;

while(t != null){

int result = key.compareTo(t.key);

if(result == 0){
current = t; 
return true;}

else if (result < 0)
t = t.left;

else
t = t.right;
}
return false;
}


public T retrieve(){
return current.data;}

public boolean insert (K key, T data){
if(root == null){
current = root = new BSTNode<K, T>(key, data);
size++;
return true;}

BSTNode<K, T > q = null;
BSTNode<K, T > p = root;

while (p != null){
int result = key.compareTo(p.key);

if (result == 0)
break;
else if (result < 0){
q=p;
p = p.left;}
else{
q=p;
p = p.right;}
}

if (p != null)
return false;

BSTNode<K, T > newNode = new BSTNode<K, T>(key, data);

if (key.compareTo(q.key) < 0)
q.left = newNode;
else
q.right = newNode;

current = newNode;
size++;
return true;
}

public boolean removeKey (K key){
K k = key;
BSTNode<K, T > q = null;
BSTNode<K, T > p = root;

while (p != null){
int result = k.compareTo(p.key);
if (result < 0){
q=p;
p = p.left;}
else if (result > 0){
q=p;
p = p.right;}
else{
if (p.left != null && p.right != null){// p has two children
BSTNode<K, T > minNode = p.right;
q = p;

while (minNode.left != null){
q = minNode;
minNode = minNode.left;
}
p.key = minNode.key;
p.data = minNode.data;
k = minNode.key;
p = minNode;}

if (p.left != null)
p = p.left;
else
p = p.right;

if (q == null)
root = p;
else{
if (k.compareTo (q.key) < 0)
q.left = p;
else
q.right = p;
}
current = root;
size--;
return true;
}
}
return false;
}

public LinkedList<T> inOrder(){
LinkedList<T> list = new LinkedList<T>();
inOrder(root, list);
return list;
}

private void inOrder(BSTNode<K, T> t, LinkedList<T> list){
if (t == null)
return ;

inOrder(t.left, list );
list.insert(t.data); 
inOrder(t.right, list );
}

public LinkedList<T> rangeSearch (K low, K high){
LinkedList<T> list = new LinkedList<T>();
rangeSearch(low, high, root, list);
return list;
}

private void rangeSearch(K low, K high, BSTNode<K, T> t, LinkedList<T> list){
if (t == null)
return ;

if (low.compareTo(t.key) > 0)
rangeSearch(low, high, t.right, list);

else if (high.compareTo(t.key) < 0)
rangeSearch(low, high, t.left, list);

else{
rangeSearch(low, high, t.left, list);
list.insert(t.data); 
rangeSearch(low, high, t.right, list);
}
}

public int height (){
return height (root);
}

private int height(BSTNode<K, T> t){
if (t == null)
return 0;

int left = height (t.left);
int right = height (t.right);

return 1 + (right>left ? right : left);
}

public int nbKeyComp (K key){
int count = 0 ; 
BSTNode<K, T > t = root;

while(t != null){
count++;
int result = key.compareTo(t.key);

if(result == 0)
return count ; 

else if (result < 0)
t = t.left;

else
t = t.right;
}
return count;
}

}
