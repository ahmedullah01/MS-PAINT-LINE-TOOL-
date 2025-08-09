public class Pen {
 Display_triangle t1;
    point position;
    Pen(Display_triangle t1){
        this.t1 = t1;
        position = new point(0,0);
    }
    Pen(point other , Display_triangle t1 ){
        this.t1 =t1;
        position = new point(other.x , other.y);
    }
    public void moveTo(point other){
        System.out.println(position + " to" + other);
        this.position = other;
    }
    public void lineTo(point other){
        System.out.println(position +"to" +  other);
        point startcopy = new point(this.position);
        point endcopy = new point(other);
        this.position = other;
        t1.add(startcopy,endcopy);

    }
}
