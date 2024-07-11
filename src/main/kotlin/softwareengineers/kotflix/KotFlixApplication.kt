package softwareengineers.kotflix

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class KotFlixApplication

fun main(args: Array<String>) {
	runApplication<KotFlixApplication>(*args)
}

fun test() {
	println("Hello, World!")
}
