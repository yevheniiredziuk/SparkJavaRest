package org.example;

import com.google.gson.Gson;
import spark.Spark;

import java.util.HashMap;
import java.util.Map;

public class Main {

    private static Map<Integer, Cadet> cadetMap = new HashMap<>();
    private static Gson gson = new Gson();

    public static void main(String[] args) {
        cadetMap.put(1, new Cadet(1, "John Doe", "Sergeant"));
        cadetMap.put(2, new Cadet(2, "Jane Smith", "Lieutenant"));

        Spark.port(4567);

        // GET all
        Spark.get("/cadets", ((request, response) -> {
            response.type("application/json");
            response.status(200);
            return gson.toJson(cadetMap.values());
        }));

        // GET by id
        Spark.get("/cadets/:id", ((request, response) -> {
            int id = Integer.parseInt(request.params(":id"));
            Cadet removedCadet = cadetMap.get(id);
            if(removedCadet != null){
                response.type("application/json");
                response.status(200);
                return "Cadet deleted";
            } else {
                response.status(404);
                return "Cadet not found";
            }
        }));


        // PUT add new cadet
        Spark.put("cadets/:id", ((request, response) -> {
            int id = Integer.parseInt(request.params(":id"));
            Cadet cadet = gson.fromJson(request.body(), Cadet.class);
            if(cadetMap.containsKey(id)){
                cadetMap.put(id, cadet);
                response.status(200);
                return gson.toJson(cadet);
            } else {
                response.status(404);
                return "Cadet not found";
            }
        }));

        // POST create new user
        Spark.post("/cadets", (request, response) -> {
            Cadet newCadet = gson.fromJson(request.body(), Cadet.class);
            if (cadetMap.containsKey(newCadet.getId())) {
                response.status(409);
                return "Cadet with this id already exists";
            }
            cadetMap.put(newCadet.getId(), newCadet);
            response.status(201);
            return gson.toJson(newCadet);
        });


        // DELETE cadet
        Spark.delete("/cadets/:id", ((request, response) -> {
            int id = Integer.parseInt(request.params(":id"));
            Cadet removedCadet = cadetMap.remove(id);
            if(removedCadet != null){
                response.status(200);
                return "Cadet deleted";
            } else {
                response.status(404);
                return "Cadet not found";
            }
        }));

    }
}