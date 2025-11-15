package com.smu.test_emp_model1.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.util.IllformedLocaleException;

@WebServlet("/emp/modify.do")
public class EmpModifyServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String empnoStr=req.getParameter("empno");
        empnoStr=(empnoStr.isBlank())?null:empnoStr;
        String ename=req.getParameter("ename");
        ename=(ename.isBlank())?null:ename;
        String job=req.getParameter("job");
        job=(job.isBlank())?null:job;
        String deptnoStr=req.getParameter("deptno");
        deptnoStr=(deptnoStr.isBlank())?null:deptnoStr;
        String salStr=req.getParameter("sal");
        salStr=((salStr.isBlank())?null:salStr);
        String commStr=req.getParameter("comm");
        commStr=(commStr.isBlank())?null:commStr;
        String hiredateStr=req.getParameter("hiredate");
        hiredateStr=(hiredateStr.isBlank())?null:hiredateStr;
        String mgrStr=req.getParameter("mgr");
        mgrStr=((mgrStr.isBlank())?null:mgrStr);

        Integer empno=null;
        Integer deptno=null;
        Double sal=null;
        Double comm=null;
        Integer mgr=null;
        java.sql.Date hiredate=null;



        try {
            if(empnoStr==null||ename==null)throw new IllegalArgumentException("사번이나 이름은 꼭 와야 합니다");
            empno=Integer.parseInt(empnoStr);
            if(deptnoStr!=null)deptno=Integer.parseInt(deptnoStr);
            if(salStr!=null)sal=Double.parseDouble(salStr);
            if(commStr!=null)comm=Double.parseDouble(commStr);
            if(hiredateStr!=null)hiredate=java.sql.Date.valueOf(hiredateStr);
            if(mgrStr!=null)mgr=Integer.parseInt(mgrStr);
        }catch (Exception e){ // 와야할 파라미터가 안옴
            e.printStackTrace();
            resp.sendError(400);
            return;
        }
        String sql="UPDATE EMP SET ENAME=?,SAL=?,COMM=?,JOB=?,DEPTNO=?,HIREDATE=?,MGR=? WHERE EMPNO=?";
        String url="jdbc:oracle:thin:@//localhost:1521/XEPDB1";
        String user="scott";
        String password="tiger";
        try(Connection conn=DriverManager.getConnection(url,user,password);
            PreparedStatement ps=conn.prepareStatement(sql);
        ){
            ps.setString(1,ename);
            ps.setObject(2,sal);
            ps.setObject(3,comm);
            ps.setString(4,job);
            ps.setObject(5,deptno);
            ps.setDate(6,hiredate);
            ps.setObject(7,mgr);
            ps.setInt(8,empno);
            int update=ps.executeUpdate();
            if(update==1){
                resp.sendRedirect("./detail.do?empno="+empno);
            }else {
                resp.sendRedirect("./list.do");
            }



        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(500);
        }


    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String empnoStr=req.getParameter("empno");

        String sql="SELECT * FROM EMP WHERE EMPNO=?";
        String url="jdbc:oracle:thin:@//localhost:1521/XEPDB1";
        String user="scott";
        String password="tiger";
        resp.setContentType("text/html;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out=resp.getWriter();
        out.println("<h1>사원수정 양식<h1>");
        out.println("<hr>");
        out.println("<form action='./modify.do'  method='post'>");



        try{

            Class.forName("oracle.jdbc.OracleDriver");
        }catch (NumberFormatException e){
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }catch (ClassNotFoundException e){
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        try (Connection conn=DriverManager.getConnection(url,user,password);
             PreparedStatement ps=conn.prepareStatement(sql);
        ){
            Integer empno=Integer.parseInt(empnoStr);
            ps.setInt(1,empno);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){
                    String ename=rs.getString("ename");
                    String job=rs.getString("job");
                    Object deptno=rs.getObject("deptno");
                    Object mgr=rs.getObject("mgr");
                    Object sal=rs.getObject("sal");
                    Object comm=rs.getObject("comm");
                    java.sql.Date hiredate=rs.getDate("hiredate");
                    String hiredateStr=(hiredate!=null)?hiredate.toLocalDate().toString():"";

                    out.println("<p><label>사번 : <input name='empno' value='"+empno+"'></label></p>");
                    out.println("<p><label>이름 : <input name='ename' value='"+ename+"'></label></p>");
                    out.println("<p><label>부서번호 : <input name='deptno' value='"+(deptno!=null?deptno:"")+"'></label></p>");
                    out.println("<p><label>직책 : <input name='job' value='"+(job!=null?job:"")+"'></label></p>");
                    out.println("<p><label>상사 : <input name='mgr' value='"+(mgr!=null?mgr:"")+"'></label></p>");
                    out.println("<p><label>급여 : <input name='sal' value='"+(sal!=null?sal:"")+"'></label></p>");
                    out.println("<p><label>상여 : <input name='comm' value='"+(comm!=null?comm:"")+"'></label></p>");
                    out.println("<p><label>입사일 : <input name='hiredate' value='"+hiredateStr+"' type='date'></label></p>");
                    out.println("<p>");
                    out.println("<button type='submit'>제출</button>");
                    out.println("<button type='reset'>초기화</button>");
                    out.println("<button type='button' onclick='history.back()'>뒤로가기</button>");
//                    out.println("<button type='button' onclick='location.href='./remove.do?empno="+empno+"'`>뒤로가기</button>");
                    out.println("<a href='./remove.do?empno="+empno+"'>삭제</a>");
                    out.println("</p>");


                }else {
                    out.println("<h2>조회한 사원이 없습니다.</h2>");
                }
            }



        }catch (Exception e){
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }


        out.println(" </form>");
    }
}
