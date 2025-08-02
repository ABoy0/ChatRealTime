package com.classchat.ChatRealTime.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.classchat.ChatRealTime.model.Room;
import com.classchat.ChatRealTime.repository.RoomRepository;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    // ✅ Lấy danh sách phòng
    @GetMapping
    public List<Room> getAllRooms() {
        return roomRepository.findAll(Sort.by("name"));
    }

    // ✅ Tạo phòng mới (TEACHER hoặc ADMIN)
    @PreAuthorize("hasAuthority('TEACHER') or hasAuthority('ADMIN')")
    @PostMapping("/create")
    public Room createRoom(@RequestBody Room room) {
        return roomRepository.save(room);
    }

    // ✅ Lấy thông tin 1 phòng
    @GetMapping("/{id}")
    public Room getRoomById(@PathVariable Integer id) {
        return roomRepository.findById(id).orElse(null);
    }

    // ✅ Cập nhật phòng (TEACHER hoặc ADMIN)
    @PreAuthorize("hasAuthority('TEACHER') or hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public Room updateRoom(@PathVariable Integer id, @RequestBody Room updatedRoom) {
        Room room = roomRepository.findById(id).orElse(null);
        if (room != null) {
            room.setName(updatedRoom.getName());
            return roomRepository.save(room);
        }
        return null;
    }

    // ✅ Xóa phòng (TEACHER hoặc ADMIN)
    @PreAuthorize("hasAuthority('TEACHER') or hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteRoom(@PathVariable Integer id) {
        roomRepository.deleteById(id);
    }

    // ✅ Kiểm tra số phòng
    @GetMapping("/test")
    public String testRoomCount() {
        return "Tổng số phòng: " + roomRepository.count();
    }

    @Autowired
    private javax.sql.DataSource dataSource;

    // ✅ Hiển thị thông tin DB
    @GetMapping("/db-info")
    public String showDbInfo() throws Exception {
        var meta = dataSource.getConnection().getMetaData();
        return "Spring Boot đang kết nối tới DB URL: " + meta.getURL();
    }


    
}