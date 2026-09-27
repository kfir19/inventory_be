package com.kfir.inventory_be.controllers;

import com.kfir.inventory_be.models.Location;
import com.kfir.inventory_be.models.dto.LocationDTO;
import com.kfir.inventory_be.services.LocationService;
import com.kfir.inventory_be.utils.ObjectMapperUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/locations")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@RequiredArgsConstructor
public class LocationRestController {

    private final LocationService locationService;

    @GetMapping(value = "/")
    public List<LocationDTO> getAllLocations() {
        return ObjectMapperUtils.mapAll(locationService.findAll(), LocationDTO.class);
    }

    @GetMapping(value = "/byId/{id}")
    public LocationDTO getLocationById(@PathVariable("id") UUID locationId) {
        return ObjectMapperUtils.map(locationService.findLocationById(locationId), LocationDTO.class);
    }

    @PostMapping(value = "/save")
    public ResponseEntity<LocationDTO> saveOrUpdateLocation(@RequestBody LocationDTO locationDTO) {
        locationService.save(ObjectMapperUtils.map(locationDTO, Location.class));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping(value = "/saveAll")
    public ResponseEntity<List<LocationDTO>> saveOrUpdateLocation(@RequestBody List<LocationDTO> locationDTO) {
        locationService.saveAll(ObjectMapperUtils.mapAll(locationDTO, Location.class));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping(value = "/delete/{locationId}")
    public ResponseEntity<LocationDTO> deleteLocationById(@PathVariable("locationId") UUID locationId) {
        locationService.deleteLocationById(locationId);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
