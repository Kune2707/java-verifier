// The three kinds of nodes in an expression tree
interface Expr {}

record IntLit(int value) implements Expr {}                        // integer literal, e.g. 2
record Var(String name) implements Expr {}                         // variable, e.g. x
record Bin(String op, Expr left, Expr right) implements Expr {}    // binary operation with two children

public class Main {
  public static void main(String[] args) {
    // Tree for: 2 * x > 5
    Expr e = new Bin(">",
        new Bin("*", new IntLit(2), new Var("x")),
        new IntLit(5));
    System.out.println(e);

    // Tree for: x - 2 >= 0
    Expr e2 = new Bin(">=", new Bin("-", new Var("x"), new IntLit(2)),
    new IntLit(0));
    System.out.println(e2);
    // doubled = price * 2;
    // result = doubled - 10;
    // promise: result >= 0
    Expr promise = new Bin(">=", new Var("result"), new IntLit(0));
    Expr middle = wpAssign("result", new Bin("-", new Var("doubled"), new IntLit(10)), promise);
    Expr start = wpAssign("doubled", new Bin("*", new Var("price"), new IntLit(2)), middle);
    System.out.println(middle);
    System.out.println(start);
    for (int i = 0; i <= 100; i++){
      if (!check(start, i)){
        System.out.println("Bug: " + i);
      }
    }
  }
  static Expr subst(Expr tree, String varName, Expr replacement){
    if (tree instanceof IntLit){
      return tree;
    }
    else if (tree instanceof Var){
      if (((Var) tree).name().equals(varName)){
        return replacement;
      }
      else{
        return tree;
      }
    }
    Bin operation = (Bin) tree;
    Expr newLeft = subst(operation.left(), varName, replacement);
    Expr newRight = subst(operation.right(), varName, replacement);
    return new Bin(operation.op(), newLeft, newRight);
  }

  static Expr wpAssign(String varName, Expr value, Expr promise){
    return subst(promise,varName,value);
  }
  static String show(Expr tree){
    if (tree instanceof IntLit){
      return "" + ((IntLit) tree).value();
    }
    else if (tree instanceof Var){
      return "" + ((Var) tree).name();
    }
    Bin operation = (Bin) tree;
    String left = show(operation.left());
    String right = show(operation.right());
    return "(" + left + " " + operation.op() + " " + right + ")";
  }
  static int calc(Expr tree, int input){
    if (tree instanceof IntLit){
      return ((IntLit) tree).value();
    }
    else if (tree instanceof Var){
      return input;
    }
    Bin operation = (Bin) tree;
    int left = calc(operation.left(), input);
    int right = calc(operation.right(), input);
    if (operation.op().equals("+")){
      return left + right;
    }
    else if (operation.op().equals("-")){
      return left - right;
    }
    else if (operation.op().equals("*")){
      return left * right;
    }
    throw new IllegalArgumentException("Cannot calculate: " + operation.op());
  }

  static boolean check(Expr condition, int input){
    Bin comparison = (Bin) condition;
    int left = calc(comparison.left(), input);
    int right = calc(comparison.right(), input);
    if (comparison.op().equals(">=")){
      return left >= right;
    }
    else if (comparison.op().equals(">")){
      return left > right;
    }
    throw new IllegalArgumentException("Cannot compare: " + comparison.op());
  }
}
