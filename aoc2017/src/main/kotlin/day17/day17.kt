package day17

//fun main() {
//    val jump = 328
//    val lst = mutableListOf(0)
//
//    var position = 0
//    for (i in 1..2017) {
//        val target = (position + jump) % lst.size + 1
//        lst.add(target, i)
//        position = target
//    }
//    println(lst[lst.indexOf(2017) + 1])
//}

fun main() {
    val jump = 328
    var lstsize = 1

    var position = 0
    var last = 0
    for (i in 1..50000000) {

        val target = (position + jump) % lstsize + 1
        lstsize++
        position = target

        if (position == 1) {
            if (i != last) {
                last = i
            }
        }
    }
    println(last)
}
