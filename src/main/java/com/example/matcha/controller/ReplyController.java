package com.example.matcha.controller;

import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.dto.ReplyDTO;
import com.example.matcha.service.ReplyService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

@RestController
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/reply/")
public class ReplyController {

    private final ReplyService replyService;

    @PostMapping("/register")
    public Map<String, String> replyRegister(@RequestBody ReplyDTO replyDTO, Principal principal){
        Long rno = replyService.register(replyDTO, principal);
        Map<String, String> result = new HashMap<>();
        result.put("rno", Long.toString(rno));
        return result;
    }

    @GetMapping("/promotionReplyList/{pno}")
    public PageResponseDTO<ReplyDTO> promotionReplyList(@PathVariable("pno") Long pno, PageRequestDTO pageRequestDTO){

        log.info("리플컨트롤러 들어온 pno: "+pno);
        log.info("리플컨트롤러 들어온 dto: "+pageRequestDTO);

        PageResponseDTO<ReplyDTO> pageResponseDTO =
                replyService.listOfPromotion(pno,pageRequestDTO) ;

        return pageResponseDTO;
    }

    @GetMapping("/boardReplyList/{bno}")
    public PageResponseDTO<ReplyDTO> boardReplyList(@PathVariable("bno") Long bno,
                                                    PageRequestDTO pageRequestDTO) throws ParseException {
        log.info("현재 본문 : " + bno);
        log.info("pageRequestDTO : " + pageRequestDTO);

        PageResponseDTO<ReplyDTO> pageResponseDTO =
                replyService.listOfBoard(bno, pageRequestDTO);

        return pageResponseDTO;
    }

    @PutMapping("/modify/{rno}")
    public Map<String, Long> replyModify(@PathVariable("rno") Long rno, @RequestBody ReplyDTO replyDTO){
        replyDTO.setRno(rno);
        replyService.modify(replyDTO);
        Map<String, Long> map = new HashMap<>();
        map.put("rno", rno);
        return map;
    }

    @DeleteMapping("/remove/{rno}")
    public Map<String, Long> replyRemove(@PathVariable("rno") Long rno) {
        replyService.remove(rno);
        Map<String, Long> map = new HashMap<>();
        map.put("rno", rno);
        return map;
    }
}
