package org.example.controller;


import org.example.domain.dto.NoteDTO;
import org.example.domain.entity.Note;
import org.example.domain.entity.ReportVO;
import org.example.domain.vo.LocationVO;
import org.example.domain.vo.NoteDetailVO;
import org.example.domain.vo.NoteVO;
import org.example.result.PageResult;
import org.example.result.Result;
import org.example.service.INoteService;
import org.example.service.MinioService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author author
 * @since 2025-12-06
 */
@RestController
@RequestMapping("/note")
public class NoteController {

    @Autowired
    private INoteService INoteService;

    @PostMapping("/uploadCover")
    public Result uploadCover(@RequestParam MultipartFile coverUrl) {
        return INoteService.uploadCover(coverUrl);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Note note){
        return INoteService.saveNote(note);
    }

    @GetMapping("/list")
    public Result<PageResult<NoteVO>> getDateList(
            @RequestParam Integer page,
            @RequestParam Integer size,
            @RequestParam String keyword,
            @RequestParam Long userId,
            @RequestParam (required = false)LocalDate startDate,
            @RequestParam (required = false)LocalDate endDate,
            @RequestParam (required = false)Long typeId
            ) {
        NoteDTO noteDTO = new NoteDTO();
        noteDTO.setPage(page);
        noteDTO.setSize(size);
        noteDTO.setKeyword(keyword);
        noteDTO.setUserId(userId);
        noteDTO.setStartDate(startDate);
        noteDTO.setEndDate(endDate);
        noteDTO.setTypeId(typeId);
        return INoteService.getDateList(noteDTO);
    }

    @GetMapping("/detail/{id}")
    public Result<NoteDetailVO> getDetail(@PathVariable Long id) {
        return INoteService.getDetail(id);
    }

    @GetMapping("/report")
    public Result<List<ReportVO>> report(@RequestParam Long userId) {
        return INoteService.report(userId);
    }

    @GetMapping ("/location/list")
    public Result<List<LocationVO>> getLocationList(@RequestParam Long userId) {
        return INoteService.getLocationList(userId);
    }

    @PutMapping ("/update")
    public Result update(@RequestBody Note note) {
        return INoteService.updateNote(note);
    }

    @DeleteMapping ("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        return INoteService.delete(id);
    }
}
