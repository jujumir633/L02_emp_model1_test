package com.smu.test_emp_model1.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/emp/detail.do")
public class EmpDetailServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String empnoStr=req.getParameter("empno");
        int empno=Integer.parseInt(empnoStr);
        String url="jdbc:oracle:thin:@//localhost:1521/XEPDB1";
        String user="scott";
        String pw="tiger";


        try {
            String sql="select * from emp where empno=?";
            Class.forName("oracle.jdbc.OracleDriver");
            try (Connection conn= DriverManager.getConnection(url,user,pw);
                 PreparedStatement ps=conn.prepareStatement(sql);
            ){
                ps.setInt(1,empno);
                try(ResultSet rs=ps.executeQuery();){
                    resp.setContentType("text/html;charset=utf-8");
                    resp.setCharacterEncoding("utf-8");
                    PrintWriter out=resp.getWriter();
                    out.println("<h1>사원 상세 페이지</h1>");
                    out.println("<hr>");

                    if(rs.next()){
                        out.println("<p>사번(empno) :"+rs.getInt("empno")+"</p>");
                        out.println("<p>이름(ename) :"+rs.getString("ename")+"</p>");
                        out.println("<p>직책(job) :"+rs.getString("job")+"</p>");
                        out.println("<p>입사일(hiredate) :"+rs.getString("hiredate")+"</p>");
                        out.println("<p>급여(sal) :"+rs.getDouble("sal")+"</p>");
                        out.println("<p>상여(comm) :"+rs.getDouble("comm")+"</p>");
                        out.println("<p>상사번호(mgr) :"+rs.getInt("mgr")+"</p>");
                        out.println("<p>부서번호(deptno) :"+rs.getInt("deptno")+"</p>");

                        out.println("<p><a href='./modify.do?empno="+rs.getInt("empno")+"'>사원수정(사원상세와 똑같은데 html만 form)</a></p>");



                    }else {
                        out.println("<p>데이터 삭제(이미 삭제된 사원)</p>");
                        out.println("<p><a href='./list.do'>사원리스트</a></p>");
                    }
                }
            }

        }catch (NumberFormatException e){
            e.printStackTrace();
            resp.sendError(400);
        }catch (Exception e){
            e.printStackTrace();
            resp.sendError(500);
        }

    }
}
