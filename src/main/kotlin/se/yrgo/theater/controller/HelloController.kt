package se.yrgo.theater.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HelloController {
    @GetMapping("/helloworld")
    fun hello(model : Model):String {
        model.addAttribute("message", "Hello World!")
        return ("helloworld")
    }
}