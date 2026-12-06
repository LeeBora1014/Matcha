package com.example.matcha.service;

import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.dto.PromotionDTO;
import com.example.matcha.dto.ReplyDTO;
import com.example.matcha.entity.Board;
import com.example.matcha.entity.MemberUser;
import com.example.matcha.entity.Promotion;
import com.example.matcha.entity.Reply;
import com.example.matcha.repository.BoardRepository;
import com.example.matcha.repository.MemberUserRepository;
import com.example.matcha.repository.PromotionRepository;
import com.example.matcha.repository.ReplyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Log4j2
@Transactional
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final ModelMapper modelMapper;
    private final PromotionRepository promotionRepository;
    private final BoardRepository boardRepository;
    private final MemberUserRepository memberUserRepository;

    public Long register(ReplyDTO replyDTO, Principal principal){
        Reply reply = modelMapper.map(replyDTO, Reply.class);
        MemberUser memberUser = memberUserRepository.findMemberUserByEmail(principal.getName());
        reply.setWriter(memberUser.getNickName());
        if (replyDTO.getBno() != null) {
            Board board = boardRepository.findById(replyDTO.getBno()).get();
            reply.setBoard(board);
        }
        if (replyDTO.getPno() != null) {
            Promotion promotion = promotionRepository.findById(replyDTO.getPno()).get();
            reply.setPromotion(promotion);
        }
        return replyRepository.save(reply).getRno();
    }

    public PageResponseDTO<ReplyDTO> listOfPromotion(Long pno, PageRequestDTO pageRequestDTO){

        Pageable pageable = PageRequest.of(pageRequestDTO.getPage() <=0 ? 0 : pageRequestDTO.getPage()-1,
                pageRequestDTO.getSize(),
                Sort.by("rno").descending());

        Page<Reply> replies = replyRepository.listOfPromotion(pno,pageable);
        List<ReplyDTO> replyDTOList = replies.getContent()
                .stream().map(reply -> modelMapper.map(reply,ReplyDTO.class).setPno(reply.getPromotion().getPno()))
                .collect(Collectors.toList());

//        replyDTOList.forEach(replyDTO -> log.info("찾아온 리플 리스트 = "+replyDTOList));

        return PageResponseDTO.<ReplyDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .DTOList(replyDTOList)
                .total((int) replies.getTotalElements())
                .build();
    }

    public PageResponseDTO<ReplyDTO> listOfBoard(Long bno, PageRequestDTO pageRequestDTO) throws ParseException {

        Pageable pageable = PageRequest
                .of(pageRequestDTO.getPage() <= 0 ? 0 : pageRequestDTO.getPage()-1,
                        pageRequestDTO.getSize(),
                        Sort.by("rno").descending());

        Page<Reply> result = replyRepository.listOfBoard(bno, pageable);

        log.info("변환값 : " + result);

        List<ReplyDTO> replyDTOList = result.getContent()
                .stream().map(reply -> modelMapper.map(reply, ReplyDTO.class))
                .collect(Collectors.toList());

//        for (ReplyDTO replyDTO : replyDTOList){
//
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//            replyDTO.setRegDate(LocalDateTime.parse(replyDTO.getRegDate().format(formatter)));
//
//        }

        replyDTOList.forEach(replyDTO -> log.info(replyDTO));

        return PageResponseDTO.<ReplyDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .DTOList(replyDTOList)
                .total((int) result.getTotalElements())
                .build();

    }

    public void modify(ReplyDTO replyDTO){
        Reply reply = replyRepository.findById(replyDTO.getRno()).get();
        reply.changeComment(replyDTO.getComment());
        replyRepository.save(reply);
    }

    public void remove(Long rno){
        replyRepository.deleteById(rno);
    }
}
