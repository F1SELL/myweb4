package org.example.service;


import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import org.example.dao.PointRepository;
import org.example.dto.CheckRequest;
import org.example.dto.LeaderBoard;
import org.example.entity.Point;
import org.example.entity.User;
import org.example.exception.ValidationException;
import org.example.tools.ValidationAnswer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Stateless
public class AreaCheckService {

    private final Set<Double> validValues = Set.of(-4.0, -3.0, -2.0, -1.0, 0.0, 1.0, 2.0, 3.0, 4.0);


    @EJB
    private PointRepository pointRepository;


    public Point checkPoint(CheckRequest request, User user){
        Long startTime = System.currentTimeMillis();
        ValidationAnswer answer = validate(request);
        if (!answer.status()) throw ValidationException.withDescription(answer.parameter(), answer.message());
        boolean hit = checkHit(request.getX(), request.getY(), request.getR());
        Point point = Point.builder()
                .x(request.getX())
                .y(request.getY())
                .r(request.getR())
                .hit(hit)
                .currentTime(LocalDateTime.now())
                .executionTime(System.currentTimeMillis() - startTime)
                .user(user)
                .build();
        return pointRepository.save(point);
    }



    private ValidationAnswer validate(CheckRequest params){
        try{
            if (params.getR() == null) {
                return new ValidationAnswer(false, "r", "отсутствует или не корректен");
            }
            if (params.getX() == null) {
                return new ValidationAnswer(false, "x","отсутствует или не корректен");
            }
            if (params.getY() == null) {
                return new ValidationAnswer(false, "y","отсутствует или не корректен");
            }

            boolean validX = false;
            for (Double num: validValues){
                BigDecimal validXBigDecimal = BigDecimal.valueOf(num);
                if (params.getX().compareTo(validXBigDecimal) == 0){
                    validX = true;
                    break;
                }
            }
            if (!validX){
                return new ValidationAnswer(false,  "x","должен быть из: " + validValues);
            }

            boolean validR = false;
            for(Double num: validValues){
                if (num.equals(params.getR().doubleValue())){
                    validR = true;
                    break;
                }
            }
            if (!validR){
                return new ValidationAnswer(false,  "r","должен быть из: " + validValues);
            }

            BigDecimal minusThree = new BigDecimal(-3);
            BigDecimal five = new BigDecimal(5);
            if (params.getY().compareTo(minusThree) <= 0 || params.getY().compareTo(five) >= 0){
                return new ValidationAnswer(false,"y", "должен быть от -3 до 5 текущее=>" + params.getY());
            }
            return new ValidationAnswer(true, null,null);

        }
        catch (Exception ex){
            return new ValidationAnswer(false, "error","Ошибка валидации: " + ex.getMessage());
        }
    }

    private boolean checkHit(BigDecimal x, BigDecimal y, Float rF){
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal r = BigDecimal.valueOf(rF);

        if (x.compareTo(zero) <= 0 && x.compareTo(r.negate()) >= 0 &&
                y.compareTo(zero) >= 0 && y.compareTo(r) <= 0) {
            return true;
        }

        if (x.compareTo(r) <= 0 && x.compareTo(zero) >= 0 &&
                y.compareTo(r.negate()) >= 0 && y.compareTo(zero) <= 0) {
            BigDecimal condition = x.subtract(r);
            if (y.compareTo(condition) >= 0) {
                return true;
            }
        }

        if (x.compareTo(zero) >= 0 && y.compareTo(zero) >= 0) {
            BigDecimal xSquared = x.multiply(x);
            BigDecimal ySquared = y.multiply(y);
            BigDecimal quarterRSquared = r.multiply(r);

            BigDecimal sumSquares = xSquared.add(ySquared);
            if (sumSquares.compareTo(quarterRSquared) <= 0) {
                return true;
            }
        }
        return false;
    }


    public List<LeaderBoard> getLeaderBoard(){
        return pointRepository.getTop();
    }

}
